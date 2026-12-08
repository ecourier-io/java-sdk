package io.ecourier.sdk;

import java.util.Optional;

/** Registration returned by a network directory. */
public final class ParticipantLookupData {
  private final Channel channel;
  private final Mode mode;
  private final String entityName;
  private final Optional<String> country;
  private final String registrationDate;
  private final String orgNo;
  private final String registryUrl;

  ParticipantLookupData(Fields fields) {
    channel = fields.required("channel", value -> Channel.of(Fields.string(value)));
    mode = fields.required("mode", value -> Mode.of(Fields.string(value)));
    entityName = fields.required("entityName", Fields::string);
    country = fields.optional("country", Fields::string);
    registrationDate = fields.required("registrationDate", Fields::string);
    orgNo = fields.required("orgNo", Fields::string);
    registryUrl = fields.required("registryUrl", Fields::string);
  }

  /** {@return the network that was searched} */
  public Channel getChannel() {
    return channel;
  }

  /** {@return whether the registry was queried in test or live mode} */
  public Mode getMode() {
    return mode;
  }

  /** {@return the registered legal name of the participant} */
  public String getEntityName() {
    return entityName;
  }

  /** {@return the country of registration when available} */
  public Optional<String> getCountry() {
    return country;
  }

  /** {@return the date of registration in YYYY-MM-DD format} */
  public String getRegistrationDate() {
    return registrationDate;
  }

  /** {@return the organisation registration number} */
  public String getOrgNo() {
    return orgNo;
  }

  /** {@return the page for this participant in the registry} */
  public String getRegistryUrl() {
    return registryUrl;
  }

  @Override
  public String toString() {
    return "ParticipantLookupData{channel="
        + channel
        + ", mode="
        + mode
        + ", entityName="
        + entityName
        + ", country="
        + country.orElse(null)
        + ", registrationDate="
        + registrationDate
        + ", orgNo="
        + orgNo
        + ", registryUrl="
        + registryUrl
        + "}";
  }
}
