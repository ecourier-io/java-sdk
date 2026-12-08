package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** The server could not process the request. */
public final class BadRequestException extends EcourierException {
  private static final long serialVersionUID = 1L;

  /**
   * Creates an error for an HTTP reply.
   *
   * @param message the text to show the caller
   * @param response the response, including its body
   * @param errorCode the machine-readable code, or null when absent
   */
  public BadRequestException(String message, HttpResponse<byte[]> response, String errorCode) {
    super(message, response, errorCode);
  }
}
