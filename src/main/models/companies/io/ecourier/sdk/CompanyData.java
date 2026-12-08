package io.ecourier.sdk;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Registration, participants and authorisation of a company. */
public final class CompanyData {
  private final String id;
  private final String name;
  private final Mode mode;
  private final String companyNo;
  private final Instant createdAt;
  private final Instant updatedAt;
  private final String country;
  private final Optional<CompanyAuthorisationData> authorisation;
  private final List<CompanyParticipantData> participants;
  private final String webUrl;

  CompanyData(Fields fields) {
    id = fields.required("id", Fields::string);
    name = fields.required("name", Fields::string);
    mode = fields.required("mode", value -> Mode.of(Fields.string(value)));
    companyNo = fields.required("company_no", Fields::string);
    createdAt = fields.required("created_at", Fields::instant);
    updatedAt = fields.required("updated_at", Fields::instant);
    country = fields.required("country", Fields::string);
    authorisation =
        fields.optional(
            "authorisation",
            fields.model(CompanyAuthorisationData.class, CompanyAuthorisationData::new));
    participants =
        fields.list(
            "participants",
            fields.model(CompanyParticipantData.class, CompanyParticipantData::new));
    webUrl = fields.required("web_url", Fields::string);
  }

  /** {@return the company identifier} */
  public String getId() {
    return id;
  }

  /** {@return the legal name of the company} */
  public String getName() {
    return name;
  }

  /** {@return whether the registration is live or in test mode} */
  public Mode getMode() {
    return mode;
  }

  /** {@return the company's registration number} */
  public String getCompanyNo() {
    return companyNo;
  }

  /** {@return when the company was created} */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** {@return when the registration was last changed} */
  public Instant getUpdatedAt() {
    return updatedAt;
  }

  /** {@return the country of registration} */
  public String getCountry() {
    return country;
  }

  /** {@return the agreement when one has been created} */
  public Optional<CompanyAuthorisationData> getAuthorisation() {
    return authorisation;
  }

  /** {@return the participants registered for this company} */
  public List<CompanyParticipantData> getParticipants() {
    return participants;
  }

  /** {@return the company's page in the eCourier portal} */
  public String getWebUrl() {
    return webUrl;
  }

  @Override
  public String toString() {
    return "CompanyData{id="
        + id
        + ", name="
        + name
        + ", mode="
        + mode
        + ", companyNo="
        + companyNo
        + ", createdAt="
        + createdAt
        + ", updatedAt="
        + updatedAt
        + ", country="
        + country
        + ", authorisation="
        + authorisation.orElse(null)
        + ", participants="
        + participants
        + ", webUrl="
        + webUrl
        + "}";
  }
}
