package io.ecourier.sdk;

/** The sender or recipient of a document. */
public final class DocumentParticipantData {
  private final String fullIdentifier;
  private final IdentifierScheme scheme;
  private final String schemeIcd;
  private final String identifier;

  DocumentParticipantData(Fields fields) {
    fullIdentifier = fields.required("full_identifier", Fields::string);
    scheme = fields.required("scheme", value -> IdentifierScheme.of(Fields.string(value)));
    schemeIcd = fields.required("scheme_icd", Fields::string);
    identifier = fields.required("identifier", Fields::string);
  }

  /** {@return the identifier prefixed with its ICD code} */
  public String getFullIdentifier() {
    return fullIdentifier;
  }

  /** {@return the scheme that issued the identifier} */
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

  @Override
  public String toString() {
    return "DocumentParticipantData{fullIdentifier="
        + fullIdentifier
        + ", scheme="
        + scheme
        + ", schemeIcd="
        + schemeIcd
        + ", identifier="
        + identifier
        + "}";
  }
}
