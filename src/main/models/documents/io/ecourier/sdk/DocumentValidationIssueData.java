package io.ecourier.sdk;

import java.util.Optional;

/** One error or warning reported by validation. */
public final class DocumentValidationIssueData {
  private final Optional<String> code;
  private final String message;
  private final Optional<String> location;

  DocumentValidationIssueData(Fields fields) {
    code = fields.optional("code", Fields::string);
    message = fields.required("message", Fields::string);
    location = fields.optional("location", Fields::string);
  }

  /** {@return the validation rule code} */
  public Optional<String> getCode() {
    return code;
  }

  /** {@return the message returned by the validator} */
  public String getMessage() {
    return message;
  }

  /** {@return the location of the issue in the document} */
  public Optional<String> getLocation() {
    return location;
  }

  @Override
  public String toString() {
    return "DocumentValidationIssueData{code="
        + code.orElse(null)
        + ", message="
        + message
        + ", location="
        + location.orElse(null)
        + "}";
  }
}
