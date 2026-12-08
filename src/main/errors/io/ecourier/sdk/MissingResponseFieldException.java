package io.ecourier.sdk;

/** A successful response omitted a required field. */
public final class MissingResponseFieldException extends RuntimeException {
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
   */
  public MissingResponseFieldException(String dataClass, String field) {
    super("Missing " + dataClass + " field " + field);
    this.dataClass = dataClass;
    this.field = field;
  }

  /** {@return the enclosing model's name} */
  public String getDataClass() {
    return dataClass;
  }

  /** {@return the field name used by the API} */
  public String getField() {
    return field;
  }
}
