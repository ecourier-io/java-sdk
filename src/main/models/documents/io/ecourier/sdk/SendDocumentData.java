package io.ecourier.sdk;

/** The result of submitting a document. */
public final class SendDocumentData {
  private final String id;

  SendDocumentData(Fields fields) {
    id = fields.required("id", Fields::string);
  }

  /** {@return the identifier assigned to the submitted document} */
  public String getId() {
    return id;
  }

  @Override
  public String toString() {
    return "SendDocumentData{id=" + id + "}";
  }
}
