package io.ecourier.sdk;

import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The server returned field validation errors. */
public final class ValidationException extends EcourierException {
  private static final long serialVersionUID = 1L;
  private final transient Map<String, List<String>> errors;

  /**
   * Creates an error for an HTTP reply.
   *
   * @param message the text to show the caller
   * @param response the response, including its body
   * @param errorCode the machine-readable code, or null when absent
   * @param errors messages grouped by the field name on the wire
   */
  public ValidationException(
      String message,
      HttpResponse<byte[]> response,
      String errorCode,
      Map<String, List<String>> errors) {
    super(message, response, errorCode);
    var copy = new LinkedHashMap<String, List<String>>();
    errors.forEach((field, messages) -> copy.put(field, List.copyOf(messages)));
    this.errors = Map.copyOf(copy);
  }

  /** {@return immutable messages for the rejected fields} */
  public Map<String, List<String>> getErrors() {
    return errors;
  }
}
