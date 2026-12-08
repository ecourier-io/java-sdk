package io.ecourier.sdk;

/** The participant's registered company. */
public final class ParticipantCompanyData {
  private final String id;
  private final String name;

  ParticipantCompanyData(Fields fields) {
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
    return "ParticipantCompanyData{id=" + id + ", name=" + name + "}";
  }
}
