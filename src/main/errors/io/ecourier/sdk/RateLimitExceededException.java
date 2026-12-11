package io.ecourier.sdk;

import java.math.BigInteger;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The team sent more requests in a minute than its rate limit allows (HTTP 429). The SDK does not
 * send the request again. Each getter reads its own response header and is empty if the header is
 * missing, contains anything other than digits, or exceeds the range of its integer or timestamp.
 * The original headers are available through {@link #getResponse()}.
 */
public final class RateLimitExceededException extends EcourierException {
  private static final long serialVersionUID = 1L;
  private static final Pattern DIGITS = Pattern.compile("[0-9]+");
  private static final BigInteger LATEST = BigInteger.valueOf(Instant.MAX.getEpochSecond());

  /** The {@code Retry-After} header. */
  private final Integer retryAfter;

  /** The {@code X-RateLimit-Limit} header. */
  private final Integer limit;

  /** The {@code X-RateLimit-Remaining} header. */
  private final Integer remaining;

  /** The {@code X-RateLimit-Reset} header. */
  private final Instant resetsAt;

  /**
   * Creates an error for an HTTP reply, and reads the rate limit headers of the reply.
   *
   * @param message the text to show the caller
   * @param response the response, including its headers and body
   * @param errorCode the machine-readable code, or null when absent
   */
  public RateLimitExceededException(
      String message, HttpResponse<byte[]> response, String errorCode) {
    super(message, response, errorCode);
    retryAfter = integer(response, "Retry-After");
    limit = integer(response, "X-RateLimit-Limit");
    remaining = integer(response, "X-RateLimit-Remaining");
    resetsAt =
        digits(response, "X-RateLimit-Reset")
            .filter(seconds -> seconds.compareTo(LATEST) <= 0)
            .map(seconds -> Instant.ofEpochSecond(seconds.longValue()))
            .orElse(null);
  }

  private static Integer integer(HttpResponse<byte[]> response, String header) {
    return digits(response, header)
        .filter(number -> number.bitLength() < Integer.SIZE)
        .map(BigInteger::intValue)
        .orElse(null);
  }

  private static Optional<BigInteger> digits(HttpResponse<byte[]> response, String header) {
    return response
        .headers()
        .firstValue(header)
        .filter(value -> DIGITS.matcher(value).matches())
        .map(BigInteger::new);
  }

  /**
   * {@return the seconds until the API takes a request from the team again} Empty when {@code
   * Retry-After} is a date. Read the header from the response in that case.
   */
  public Optional<Integer> getRetryAfter() {
    return Optional.ofNullable(retryAfter);
  }

  /** {@return the requests the team can make in a minute} */
  public Optional<Integer> getLimit() {
    return Optional.ofNullable(limit);
  }

  /** {@return the requests the team has left in the current minute} */
  public Optional<Integer> getRemaining() {
    return Optional.ofNullable(remaining);
  }

  /** {@return when the limit resets} */
  public Optional<Instant> getResetsAt() {
    return Optional.ofNullable(resetsAt);
  }
}
