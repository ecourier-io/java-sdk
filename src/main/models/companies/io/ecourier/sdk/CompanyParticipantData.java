package io.ecourier.sdk;

import java.util.List;

/** A participant registered for a company. */
public final class CompanyParticipantData {
  private final String id;
  private final String fullIdentifier;
  private final IdentifierScheme scheme;
  private final String schemeIcd;
  private final String identifier;
  private final List<Channel> channels;

  CompanyParticipantData(Fields fields) {
    id = fields.required("id", Fields::string);
    fullIdentifier = fields.required("full_identifier", Fields::string);
    scheme = fields.required("scheme", value -> IdentifierScheme.of(Fields.string(value)));
    schemeIcd = fields.required("scheme_icd", Fields::string);
    identifier = fields.required("identifier", Fields::string);
    channels = fields.list("channels", value -> Channel.of(Fields.string(value)));
  }

  /** {@return the participant identifier assigned by eCourier} */
  public String getId() {
    return id;
  }

  /** {@return the identifier prefixed with its ICD code} */
  public String getFullIdentifier() {
    return fullIdentifier;
  }

  /** {@return the scheme that issued the identifier} */
  public IdentifierScheme getScheme() {
    return scheme;
  }

  /** {@return the scheme's ICD code} */
  public String getSchemeIcd() {
    return schemeIcd;
  }

  /** {@return the identifier within its scheme} */
  public String getIdentifier() {
    return identifier;
  }

  /** {@return the configured networks} Check channel activation in the eCourier portal. */
  public List<Channel> getChannels() {
    return channels;
  }

  @Override
  public String toString() {
    return "CompanyParticipantData{id="
        + id
        + ", fullIdentifier="
        + fullIdentifier
        + ", scheme="
        + scheme
        + ", schemeIcd="
        + schemeIcd
        + ", identifier="
        + identifier
        + ", channels="
        + channels
        + "}";
  }
}
