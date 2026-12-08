package io.ecourier.sdk;

import java.util.Optional;

/** Identifiers extracted from a UBL document. */
public final class DocumentUblData {
  private final Optional<String> id;
  private final Optional<String> uuid;
  private final Optional<String> profileId;
  private final Optional<String> customizationId;

  DocumentUblData(Fields fields) {
    id = fields.optional("id", Fields::string);
    uuid = fields.optional("uuid", Fields::string);
    profileId = fields.optional("profile_id", Fields::string);
    customizationId = fields.optional("customization_id", Fields::string);
  }

  /** {@return the business document number} */
  public Optional<String> getId() {
    return id;
  }

  /** {@return the document UUID} */
  public Optional<String> getUuid() {
    return uuid;
  }

  /** {@return the business process profile identifier} */
  public Optional<String> getProfileId() {
    return profileId;
  }

  /** {@return the customization identifier} */
  public Optional<String> getCustomizationId() {
    return customizationId;
  }

  @Override
  public String toString() {
    return "DocumentUblData{id="
        + id.orElse(null)
        + ", uuid="
        + uuid.orElse(null)
        + ", profileId="
        + profileId.orElse(null)
        + ", customizationId="
        + customizationId.orElse(null)
        + "}";
  }
}
