package io.ecourier.sdk;

import java.util.List;
import java.util.Optional;

/**
 * A participant as found on a network: its business card, when it has one in the network's
 * directory, and the document types and profiles it has registered.
 */
public final class ParticipantLookupData {
  private final Channel channel;
  private final Mode mode;
  private final Optional<String> entityName;
  private final Optional<String> country;
  private final Optional<String> registrationDate;
  private final Optional<String> orgNo;
  private final String registryUrl;
  private final Optional<String> geoInfo;
  private final Optional<String> additionalInfo;
  private final List<String> websites;
  private final List<ParticipantLookupContactData> contacts;
  private final List<ParticipantLookupDocumentTypeData> documentTypes;

  ParticipantLookupData(Fields fields) {
    channel = fields.required("channel", value -> Channel.of(Fields.string(value)));
    mode = fields.required("mode", value -> Mode.of(Fields.string(value)));
    entityName = fields.optional("entityName", Fields::string);
    country = fields.optional("country", Fields::string);
    registrationDate = fields.optional("registrationDate", Fields::string);
    orgNo = fields.optional("orgNo", Fields::string);
    registryUrl = fields.required("registryUrl", Fields::string);
    geoInfo = fields.optional("geoInfo", Fields::string);
    additionalInfo = fields.optional("additionalInfo", Fields::string);
    websites = fields.list("websites", Fields::string);
    contacts =
        fields.list(
            "contacts",
            fields.model(ParticipantLookupContactData.class, ParticipantLookupContactData::new));
    documentTypes =
        fields.list(
            "documentTypes",
            fields.model(
                ParticipantLookupDocumentTypeData.class, ParticipantLookupDocumentTypeData::new));
  }

  /** {@return the network that was searched} */
  public Channel getChannel() {
    return channel;
  }

  /** {@return whether the registry was queried in test or live mode} */
  public Mode getMode() {
    return mode;
  }

  /**
   * {@return the registered legal name of the participant} Empty when it has no business card in
   * the network's directory.
   */
  public Optional<String> getEntityName() {
    return entityName;
  }

  /** {@return the country of registration when available} */
  public Optional<String> getCountry() {
    return country;
  }

  /**
   * {@return the date of registration in YYYY-MM-DD format} Empty when the participant has no
   * business card in the network's directory.
   */
  public Optional<String> getRegistrationDate() {
    return registrationDate;
  }

  /**
   * {@return the organisation registration number} Empty when the business card has none, as is
   * usual on Peppol, or when the participant has no business card in the network's directory.
   */
  public Optional<String> getOrgNo() {
    return orgNo;
  }

  /**
   * {@return a link to details of the participant} It leads to the network's directory or registry.
   * For a Peppol participant with no business card, it leads to its SML and SMP registration.
   */
  public String getRegistryUrl() {
    return registryUrl;
  }

  /** {@return free-text geographic information, when given} */
  public Optional<String> getGeoInfo() {
    return geoInfo;
  }

  /** {@return free-text additional information, when given} */
  public Optional<String> getAdditionalInfo() {
    return additionalInfo;
  }

  /** {@return the websites on the business card} The list has no items when there are none. */
  public List<String> getWebsites() {
    return websites;
  }

  /** {@return the contacts on the business card} The list has no items when there are none. */
  public List<ParticipantLookupContactData> getContacts() {
    return contacts;
  }

  /**
   * {@return the document types the participant has registered, each with the profiles it accepts
   * them with}
   */
  public List<ParticipantLookupDocumentTypeData> getDocumentTypes() {
    return documentTypes;
  }

  @Override
  public String toString() {
    return "ParticipantLookupData{channel="
        + channel
        + ", mode="
        + mode
        + ", entityName="
        + entityName.orElse(null)
        + ", country="
        + country.orElse(null)
        + ", registrationDate="
        + registrationDate.orElse(null)
        + ", orgNo="
        + orgNo.orElse(null)
        + ", registryUrl="
        + registryUrl
        + ", geoInfo="
        + geoInfo.orElse(null)
        + ", additionalInfo="
        + additionalInfo.orElse(null)
        + ", websites="
        + websites
        + ", contacts="
        + contacts
        + ", documentTypes="
        + documentTypes
        + "}";
  }
}
