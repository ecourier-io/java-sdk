package io.ecourier.sdk;

import java.net.http.HttpResponse;

/**
 * A successful response had a value that its field cannot hold, such as a number in place of text
 * or a timestamp that cannot be read. An item of the wrong type in a list names the list.
 */
public final class InvalidResponseFieldException extends UnexpectedResponseException {
  private static final long serialVersionUID = 1L;

  /** The enclosing model. */
  private final String dataClass;

  /** The wire field with the value. */
  private final String field;

  /**
   * Creates an error describing the field. The message names the model and the field, and leaves
   * out the value.
   *
   * @param dataClass the enclosing model
   * @param field the wire field with the value
   * @param response the reply with the complete body
   * @param cause the decoding failure, if any
   */
  public InvalidResponseFieldException(
      String dataClass, String field, HttpResponse<byte[]> response, Throwable cause) {
    super("Invalid " + dataClass + " field " + field, response, cause);
    this.dataClass = dataClass;
    this.field = field;
  }

  /** {@return the enclosing model's name, or {@code Page} for a page of a list} */
  public String getDataClass() {
    return dataClass;
  }

  /**
   * {@return the field name used by the API, or its place in a page, such as {@code
   * meta.last_page}}
   */
  public String getField() {
    return field;
  }
}
