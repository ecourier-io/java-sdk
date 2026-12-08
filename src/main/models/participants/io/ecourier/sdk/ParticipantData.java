package io.ecourier.sdk;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** A network participant registered for a company. */
public final class ParticipantData {
  private final String id;
  private final ParticipantCompanyData company;
  private final Optional<ParticipantCapabilitySetData> capabilitySet;
  private final Mode mode;
  private final IdentifierScheme scheme;
  private final String schemeIcd;
  private final String identifier;
  private final String fullIdentifier;
  private final List<Channel> channels;
  private final Instant createdAt;
  private final Instant updatedAt;
  private final String webUrl;

  ParticipantData(Fields fields) {
    id = fields.required("id", Fields::string);
    company =
        fields.required(
            "company", fields.model(ParticipantCompanyData.class, ParticipantCompanyData::new));
    capabilitySet =
        fields.optional(
            "capability_set",
            fields.model(ParticipantCapabilitySetData.class, ParticipantCapabilitySetData::new));
    mode = fields.required("mode", value -> Mode.of(Fields.string(value)));
    scheme = fields.required("scheme", value -> IdentifierScheme.of(Fields.string(value)));
    schemeIcd = fields.required("scheme_icd", Fields::string);
    identifier = fields.required("identifier", Fields::string);
    fullIdentifier = fields.required("full_identifier", Fields::string);
    channels = fields.list("channels", value -> Channel.of(Fields.string(value)));
    createdAt = fields.required("created_at", Fields::instant);
    updatedAt = fields.required("updated_at", Fields::instant);
    webUrl = fields.required("web_url", Fields::string);
  }

  /** {@return the identifier assigned by eCourier} */
  public String getId() {
    return id;
  }

  /** {@return the registered company} */
  public ParticipantCompanyData getCompany() {
    return company;
  }

  /** {@return the configured capability set} */
  public Optional<ParticipantCapabilitySetData> getCapabilitySet() {
    return capabilitySet;
  }

  /** {@return whether the registration is live or in test mode} */
  public Mode getMode() {
    return mode;
  }

  /** {@return the scheme that issued the participant identifier} */
  public IdentifierScheme getScheme() {
    return scheme;
  }

  /** {@return the issuing scheme's ICD code} */
  public String getSchemeIcd() {
    return schemeIcd;
  }

  /** {@return the identifier within the scheme} */
  public String getIdentifier() {
    return identifier;
  }

  /** {@return the identifier prefixed with its ICD code} */
  public String getFullIdentifier() {
    return fullIdentifier;
  }

  /** {@return the configured networks} Check channel activation in the eCourier portal. */
  public List<Channel> getChannels() {
    return channels;
  }

  /** {@return when the participant was created} */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** {@return when the registration was last changed} */
  public Instant getUpdatedAt() {
    return updatedAt;
  }

  /** {@return the participant's page in the eCourier portal} */
  public String getWebUrl() {
    return webUrl;
  }

  @Override
  public String toString() {
    return "ParticipantData{id="
        + id
        + ", company="
        + company
        + ", capabilitySet="
        + capabilitySet.orElse(null)
        + ", mode="
        + mode
        + ", scheme="
        + scheme
        + ", schemeIcd="
        + schemeIcd
        + ", identifier="
        + identifier
        + ", fullIdentifier="
        + fullIdentifier
        + ", channels="
        + channels
        + ", createdAt="
        + createdAt
        + ", updatedAt="
        + updatedAt
        + ", webUrl="
        + webUrl
        + "}";
  }
}
