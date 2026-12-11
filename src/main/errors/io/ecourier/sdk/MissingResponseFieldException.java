package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** A successful response omitted a required field, or had null for it. */
public final class MissingResponseFieldException extends UnexpectedResponseException {
  private static final long serialVersionUID = 1L;

  /** The enclosing model. */
  private final String dataClass;

  /** The missing wire field. */
  private final String field;

  /**
   * Creates an error describing the missing field.
   *
   * @param dataClass the enclosing model
   * @param field the missing wire field
   * @param response the reply with the complete body
   */
  public MissingResponseFieldException(
      String dataClass, String field, HttpResponse<byte[]> response) {
    super("Missing " + dataClass + " field " + field, response, null);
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
