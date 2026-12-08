package io.ecourier.sdk;

import java.util.List;

/** Validation results for a document. */
public final class DocumentValidationData {
  private final List<DocumentValidationIssueData> errors;
  private final List<DocumentValidationIssueData> warnings;

  DocumentValidationData(Fields fields) {
    errors =
        fields.list(
            "errors",
            fields.model(DocumentValidationIssueData.class, DocumentValidationIssueData::new));
    warnings =
        fields.list(
            "warnings",
            fields.model(DocumentValidationIssueData.class, DocumentValidationIssueData::new));
  }

  /** {@return validation errors} */
  public List<DocumentValidationIssueData> getErrors() {
    return errors;
  }

  /** {@return validation warnings} */
  public List<DocumentValidationIssueData> getWarnings() {
    return warnings;
  }

  @Override
  public String toString() {
    return "DocumentValidationData{errors=" + errors + ", warnings=" + warnings + "}";
  }
}
