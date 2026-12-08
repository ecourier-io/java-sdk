package io.ecourier.sdk;

import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.net.http.HttpResponse;
import java.util.Objects;
import java.util.Optional;

/**
 * An unsuccessful HTTP response from eCourier. Java object serialization is unsupported because
 * this exception retains the original HTTP response.
 */
public class EcourierException extends RuntimeException {
  @Serial private static final long serialVersionUID = 1L;
  private final transient HttpResponse<byte[]> response;

  /** The API error code. */
  private final String errorCode;

  /**
   * Creates an error for an HTTP reply.
   *
   * @param message the text to show the caller
   * @param response the response, including its body
   * @param errorCode the machine-readable code, or null when absent
   */
  public EcourierException(String message, HttpResponse<byte[]> response, String errorCode) {
    super(message);
    this.response = Objects.requireNonNull(response);
    this.errorCode = errorCode;
  }

  @Serial
  private void writeObject(ObjectOutputStream stream) throws NotSerializableException {
    throw new NotSerializableException(getClass().getName());
  }

  @Serial
  private void readObject(ObjectInputStream stream) throws NotSerializableException {
    // Older streams omitted the HTTP response and cannot restore a usable exception.
    throw new NotSerializableException(getClass().getName());
  }

  /** {@return the HTTP status code} */
  public int getStatus() {
    return response.statusCode();
  }

  /** {@return the response with its complete body} */
  public HttpResponse<byte[]> getResponse() {
    return response;
  }

  /** {@return the API error code when the server supplied one} */
  public Optional<String> getErrorCode() {
    return Optional.ofNullable(errorCode);
  }
}
