package io.ecourier.sdk;

/** The company associated with a document. */
public final class DocumentCompanyData {
  private final String id;
  private final String name;

  DocumentCompanyData(Fields fields) {
    id = fields.required("id", Fields::string);
    name = fields.required("name", Fields::string);
  }

  /** {@return the eCourier company identifier} */
  public String getId() {
    return id;
  }

  /** {@return the legal name of the company} */
  public String getName() {
    return name;
  }

  @Override
  public String toString() {
    return "DocumentCompanyData{id=" + id + ", name=" + name + "}";
  }
}
