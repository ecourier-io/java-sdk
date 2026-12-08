package io.ecourier.sdk;

/** The capability set assigned to the participant. */
public final class ParticipantCapabilitySetData {
  private final String id;
  private final String name;

  ParticipantCapabilitySetData(Fields fields) {
    id = fields.required("id", Fields::string);
    name = fields.required("name", Fields::string);
  }

  /** {@return the capability set identifier} */
  public String getId() {
    return id;
  }

  /** {@return the name of the capability set} */
  public String getName() {
    return name;
  }

  @Override
  public String toString() {
    return "ParticipantCapabilitySetData{id=" + id + ", name=" + name + "}";
  }
}
