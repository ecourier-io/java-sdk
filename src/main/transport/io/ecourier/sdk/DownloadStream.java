package io.ecourier.sdk;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * A download that the caller reads while it arrives. The JDK's own stream waits for the next bytes
 * without a limit. This one takes them from the HTTP client itself, so that a read can give up when
 * none arrive in time. It asks for one piece at a time, and for the next when the caller has taken
 * that one, so a slow reader holds one piece in memory.
 */
final class DownloadStream extends InputStream implements HttpResponse.BodySubscriber<InputStream> {
  private record Arrival(List<ByteBuffer> buffers, boolean last) {}

  private static final Arrival END = new Arrival(List.of(), true);
  private final BlockingQueue<Arrival> arrivals = new LinkedBlockingQueue<>();
  private final Duration idle;
  private volatile Flow.Subscription subscription;
  private volatile Throwable failure;
  private volatile boolean closed;
  // Only the thread that reads uses the fields below.
  private Iterator<ByteBuffer> pending = Collections.emptyIterator();
  private ByteBuffer buffer = ByteBuffer.allocate(0);
  private boolean ended;
  private boolean stalled;

  DownloadStream(Duration idle) {
    this.idle = idle;
  }

  @Override
  public CompletionStage<InputStream> getBody() {
    return CompletableFuture.completedStage(this);
  }

  @Override
  public void onSubscribe(Flow.Subscription arriving) {
    if (subscription != null) {
      arriving.cancel();
      return;
    }
    subscription = arriving;
    if (closed) {
      arriving.cancel();
    } else {
      arriving.request(1);
    }
  }

  @Override
  public void onNext(List<ByteBuffer> buffers) {
    arrivals.add(new Arrival(buffers, false));
  }

  @Override
  public void onError(Throwable error) {
    failure = error;
    arrivals.add(END);
  }

  @Override
  public void onComplete() {
    arrivals.add(END);
  }

  @Override
  public int read() throws IOException {
    byte[] one = new byte[1];
    return read(one, 0, 1) < 0 ? -1 : one[0] & 0xff;
  }

  @Override
  public int read(byte[] target, int offset, int length) throws IOException {
    Objects.checkFromIndexSize(offset, length, target.length);
    if (length == 0) {
      return 0;
    }
    if (!fill()) {
      return -1;
    }
    int count = Math.min(length, buffer.remaining());
    buffer.get(target, offset, count);
    return count;
  }

  private boolean fill() throws IOException {
    refuse();
    while (!buffer.hasRemaining()) {
      if (pending.hasNext()) {
        buffer = pending.next();
      } else if (ended) {
        return false;
      } else {
        pending = next().iterator();
      }
    }
    return true;
  }

  private void refuse() throws IOException {
    if (stalled) {
      throw new HttpTimeoutException("No bytes arrived for as long as the request timeout");
    }
    if (failure != null) {
      throw new IOException(failure);
    }
    if (closed) {
      throw new IOException("Stream closed");
    }
  }

  private List<ByteBuffer> next() throws IOException {
    Arrival arrival;
    try {
      arrival = arrivals.poll(TimeUnit.NANOSECONDS.convert(idle), TimeUnit.NANOSECONDS);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new IOException(ex);
    }
    if (arrival == null) {
      // Ending the exchange frees its connection, also for a caller who never closes the stream.
      close();
      stalled = true;
    } else if (arrival.last()) {
      ended = true;
    } else {
      subscription.request(1);
      return arrival.buffers();
    }
    // A download that failed, stalled or was closed ends with its error, and not as a whole one.
    refuse();
    return List.of();
  }

  @Override
  public void close() {
    closed = true;
    Flow.Subscription active = subscription;
    if (active != null) {
      active.cancel();
    }
    // A read that waits in another thread wakes up, and finds the stream closed.
    arrivals.clear();
    arrivals.add(END);
  }
}
