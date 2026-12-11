package io.ecourier.sdk;

import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.net.http.HttpResponse;
import java.util.Objects;

/**
 * A successful response could not be read as the type the method returns. It is raised as it is
 * when the body is not JSON or not a JSON object. {@link MissingResponseFieldException} and {@link
 * InvalidResponseFieldException} extend it and name the field. The request succeeded, so this is
 * not an {@link EcourierException}. Java object serialization is unsupported because this exception
 * retains the original HTTP response.
 */
public class UnexpectedResponseException extends RuntimeException {
  @Serial private static final long serialVersionUID = 1L;
  private final transient HttpResponse<byte[]> response;

  /**
   * Creates a response decoding error.
   *
   * @param message a description of the failure
   * @param response the reply with the complete body
   * @param cause the decoding failure, if any
   */
  public UnexpectedResponseException(
      String message, HttpResponse<byte[]> response, Throwable cause) {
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

  /** {@return the reply as received, with its complete body} */
  public HttpResponse<byte[]> getResponse() {
    return response;
  }
}
