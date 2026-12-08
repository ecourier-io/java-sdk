package io.ecourier.sdk;

/** Sending the request or receiving the response failed. */
public final class NetworkException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /**
   * Creates a transport error.
   *
   * @param message a description of the failure
   * @param cause the underlying transport failure
   */
  public NetworkException(String message, Throwable cause) {
    super(message, cause);
  }
}
