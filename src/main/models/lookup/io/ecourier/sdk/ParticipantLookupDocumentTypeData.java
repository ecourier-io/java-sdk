package io.ecourier.sdk;

import java.util.List;
import java.util.Optional;

/** A document type that a participant has registered on a network. */
public final class ParticipantLookupDocumentTypeData {
  private final String id;
  private final DocumentType type;
  private final Optional<String> name;
  private final List<ParticipantLookupProfileData> profiles;

  ParticipantLookupDocumentTypeData(Fields fields) {
    id = fields.required("id", Fields::string);
    type = fields.required("type", value -> DocumentType.of(Fields.string(value)));
    name = fields.optional("name", Fields::string);
    profiles =
        fields.list(
            "profiles",
            fields.model(ParticipantLookupProfileData.class, ParticipantLookupProfileData::new));
  }

  /**
   * {@return the document type identifier the participant has registered} An example is {@code
   * busdox-docid-qns::urn:oasis:names:specification:ubl:schema:xsd:Invoice-2::Invoice##...::2.1}.
   */
  public String getId() {
    return id;
  }

  /** {@return the kind of document, or {@code Other} when eCourier does not know it} */
  public DocumentType getType() {
    return type;
  }

  /**
   * {@return a readable name for the document type, such as {@code Peppol BIS 3.0}, when one can be
   * worked out}
   */
  public Optional<String> getName() {
    return name;
  }

  /** {@return the profiles, or processes, the participant accepts this document type with} */
  public List<ParticipantLookupProfileData> getProfiles() {
    return profiles;
  }

  @Override
  public String toString() {
    return "ParticipantLookupDocumentTypeData{id="
        + id
        + ", type="
        + type
        + ", name="
        + name.orElse(null)
        + ", profiles="
        + profiles
        + "}";
  }
}
