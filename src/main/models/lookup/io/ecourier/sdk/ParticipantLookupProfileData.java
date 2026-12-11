package io.ecourier.sdk;

import java.util.Optional;

/** A profile, or process, that a participant accepts a document type with. */
public final class ParticipantLookupProfileData {
  private final String id;
  private final Optional<String> name;
  private final boolean supported;

  ParticipantLookupProfileData(Fields fields) {
    id = fields.required("id", Fields::string);
    name = fields.optional("name", Fields::string);
    supported = fields.required("supported", Fields::bool);
  }

  /**
   * {@return the process identifier the participant has registered} An example is {@code
   * urn:fdc:peppol.eu:2017:poacc:billing:01:1.0}.
   */
  public String getId() {
    return id;
  }

  /** {@return the profile's name, when eCourier recognises it} */
  public Optional<String> getName() {
    return name;
  }

  /** {@return whether eCourier can send and receive documents with this profile} */
  public boolean getSupported() {
    return supported;
  }

  @Override
  public String toString() {
    return "ParticipantLookupProfileData{id="
        + id
        + ", name="
        + name.orElse(null)
        + ", supported="
        + supported
        + "}";
  }
}
