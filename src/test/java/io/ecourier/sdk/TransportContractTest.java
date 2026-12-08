package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TransportContractTest {
  private static final Duration SHORT = Duration.ofMillis(350);

  @Test
  void deadlineBeforeHeadersPreservesCause() throws Exception {
    var resume = new CountDownLatch(1);
    try (var api = new LocalApi(exchange -> LocalApi.await(resume))) {
      var client = api.client(SHORT);
      try {
        var failure = assertThrows(NetworkException.class, () -> client.request("GET", "/stall"));
        assertNotNull(failure.getCause());
      } finally {
        resume.countDown();
      }
    }
  }

  @Test
  void deadlineDuringErrorBodyIsNetworkFailure() throws Exception {
    var resume = new CountDownLatch(1);
    try (var api =
        new LocalApi(
            exchange -> {
              exchange.sendResponseHeaders(404, 8);
              exchange.getResponseBody().write(1);
              exchange.getResponseBody().flush();
              LocalApi.await(resume);
            })) {
      var client = api.client(SHORT);
      try {
        var failure = assertThrows(NetworkException.class, () -> client.request("GET", "/stall"));
        assertNotNull(failure.getCause());
      } finally {
        resume.countDown();
      }
    }
  }

  @Test
  void timeoutAndRefusalHaveDifferentMessages() throws Exception {
    String refused;
    try (var unavailable = new LocalApi(exchange -> LocalApi.reply(exchange, 200, ""))) {
      refused = unavailable.url();
    }
    var client =
        new EcourierClient("key", EcourierClientOptions.builder().baseUrl(refused).build());
    String refusal =
        assertThrows(NetworkException.class, () -> client.request("POST", "/ping")).getMessage();
    var resume = new CountDownLatch(1);
    try (var api = new LocalApi(exchange -> LocalApi.await(resume))) {
      var slow = api.client(SHORT);
      try {
        var timeout =
            assertThrows(NetworkException.class, () -> slow.request("POST", "/slow")).getMessage();
        assertNotEquals(refusal, timeout);
        assertTrue(timeout.contains("timeout"));
      } finally {
        resume.countDown();
      }
    }
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void unreadableHttpReplyPreservesNetworkCause(boolean oversized) throws Exception {
    byte[] bytes =
        (oversized
                ? "HTTP/1.1 200 OK\r\nX-Local: "
                    + "x".repeat(512 * 1024)
                    + "\r\nContent-Length: 0\r\n\r\n"
                : "This is a non-HTTP reply\r\n\r\n")
            .getBytes(StandardCharsets.US_ASCII);
    try (var socket = new ServerSocket(0, 1, InetAddress.getByAddress(new byte[] {127, 0, 0, 1}))) {
      var writer = Executors.newSingleThreadExecutor();
      try {
        var task =
            writer.submit(
                () -> {
                  try (var peer = socket.accept()) {
                    peer.getInputStream().read();
                    peer.getOutputStream().write(bytes);
                  } catch (
                      IOException ignored) { // The reader can reject the headers before the write
                    // completes.
                  }
                });
        var client =
            new EcourierClient(
                "local",
                EcourierClientOptions.builder()
                    .baseUrl("http://127.0.0.1:" + socket.getLocalPort())
                    .requestTimeout(Duration.ofSeconds(2))
                    .build());
        var error = assertThrows(NetworkException.class, () -> client.request("POST", "/check"));
        assertInstanceOf(IOException.class, error.getCause());
        task.get(3, TimeUnit.SECONDS);
      } finally {
        writer.shutdownNow();
      }
    }
  }

  @Test
  void returnsStreamBeforeLastByteArrives() throws Exception {
    var resume = new CountDownLatch(1);
    try (var api =
        new LocalApi(
            exchange -> {
              exchange.sendResponseHeaders(200, 2);
              exchange.getResponseBody().write(1);
              exchange.getResponseBody().flush();
              LocalApi.await(resume);
              exchange.getResponseBody().write(2);
            })) {
      try (InputStream body = api.client().documents().contentAsXml("local")) {
        assertEquals(1, body.read());
        resume.countDown();
        assertEquals(2, body.read());
      } finally {
        resume.countDown();
      }
    }
  }

  @Test
  void activeStreamOutlivesRequestDeadline() throws Exception {
    try (var api = new LocalApi(TransportContractTest::trickle);
        var stream = api.client(SHORT).documents().contentAsXml("local")) {
      assertEquals(12, stream.readAllBytes().length);
    }
  }

  @Test
  void silentStreamEndsReadAfterRequestTimeout() throws Exception {
    var resume = new CountDownLatch(1);
    try (var api =
        new LocalApi(
            exchange -> {
              exchange.sendResponseHeaders(200, 2);
              exchange.getResponseBody().flush();
              LocalApi.await(resume);
            })) {
      try (InputStream body = api.client(SHORT).documents().contentAsXml("local")) {
        assertThrows(HttpTimeoutException.class, body::read);
      } finally {
        resume.countDown();
      }
    }
  }

  @Test
  void closedStreamRefusesRead() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, "<Invoice/>"))) {
      InputStream body = api.client().documents().contentAsXml("local");
      body.close();
      assertThrows(IOException.class, body::read);
    }
  }

  private static void trickle(HttpExchange exchange) throws IOException {
    exchange.sendResponseHeaders(200, 12);
    for (int index = 0; index < 12; index++) {
      exchange.getResponseBody().write(index);
      exchange.getResponseBody().flush();
      try {
        Thread.sleep(55);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        throw new IOException(ex);
      }
    }
  }
}
