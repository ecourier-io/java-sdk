package io.ecourier.sdk;

import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.net.http.HttpResponse;
import java.util.Objects;

/**
 * The complete response could not be read as the expected type. Java object serialization is
 * unsupported because this exception retains the original HTTP response.
 */
public final class InvalidResponseException extends RuntimeException {
  @Serial private static final long serialVersionUID = 1L;
  private final transient HttpResponse<byte[]> response;

  /**
   * Creates a response decoding error.
   *
   * @param message a description of the failure
   * @param response the reply with the complete body
   * @param cause the decoding failure, if any
   */
  public InvalidResponseException(String message, HttpResponse<byte[]> response, Throwable cause) {
    super(message, cause);
    this.response = Objects.requireNonNull(response, "response");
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

  /** {@return the reply as received} */
  public HttpResponse<byte[]> getResponse() {
    return response;
  }
}
