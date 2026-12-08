package io.ecourier.sdk;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** A document's delivery state, participants and validation results. */
public final class DocumentData {
  private final String id;
  private final DocumentStatus status;
  private final Channel channel;
  private final Mode mode;
  private final Direction direction;
  private final DocumentType type;
  private final SubmissionFormat submissionFormat;
  private final DocumentParticipantData sender;
  private final DocumentParticipantData recipient;
  private final Optional<String> latestE2eMessageUuid;
  private final Optional<String> latestE2eTransmissionId;
  private final Optional<DocumentCompanyData> company;
  private final String webUrl;
  private final Instant createdAt;
  private final Optional<Instant> transmittedAt;
  private final DocumentUblData ubl;
  private final DocumentValidationData validation;
  private final List<DocumentAttemptData> attempts;

  DocumentData(Fields fields) {
    id = fields.required("id", Fields::string);
    status = fields.required("status", value -> DocumentStatus.of(Fields.string(value)));
    channel = fields.required("channel", value -> Channel.of(Fields.string(value)));
    mode = fields.required("mode", value -> Mode.of(Fields.string(value)));
    direction = fields.required("direction", value -> Direction.of(Fields.string(value)));
    type = fields.required("type", value -> DocumentType.of(Fields.string(value)));
    submissionFormat =
        fields.required("submission_format", value -> SubmissionFormat.of(Fields.string(value)));
    sender =
        fields.required(
            "sender", fields.model(DocumentParticipantData.class, DocumentParticipantData::new));
    recipient =
        fields.required(
            "recipient", fields.model(DocumentParticipantData.class, DocumentParticipantData::new));
    latestE2eMessageUuid = fields.optional("latest_e2e_message_uuid", Fields::string);
    latestE2eTransmissionId = fields.optional("latest_e2e_transmission_id", Fields::string);
    company =
        fields.optional(
            "company", fields.model(DocumentCompanyData.class, DocumentCompanyData::new));
    webUrl = fields.required("web_url", Fields::string);
    createdAt = fields.required("created_at", Fields::instant);
    transmittedAt = fields.optional("transmitted_at", Fields::instant);
    ubl = fields.required("ubl", fields.model(DocumentUblData.class, DocumentUblData::new));
    validation =
        fields.required(
            "validation", fields.model(DocumentValidationData.class, DocumentValidationData::new));
    attempts =
        fields.list("attempts", fields.model(DocumentAttemptData.class, DocumentAttemptData::new));
  }

  /** {@return the identifier assigned to the document} */
  public String getId() {
    return id;
  }

  /** {@return the current delivery state} */
  public DocumentStatus getStatus() {
    return status;
  }

  /** {@return the network carrying the document} */
  public Channel getChannel() {
    return channel;
  }

  /** {@return whether the document was exchanged in test or live mode} */
  public Mode getMode() {
    return mode;
  }

  /** {@return whether the document was sent or received} */
  public Direction getDirection() {
    return direction;
  }

  /** {@return the kind of business document} */
  public DocumentType getType() {
    return type;
  }

  /** {@return the encoding used for submission} */
  public SubmissionFormat getSubmissionFormat() {
    return submissionFormat;
  }

  /** {@return the sending participant} */
  public DocumentParticipantData getSender() {
    return sender;
  }

  /** {@return the receiving participant} */
  public DocumentParticipantData getRecipient() {
    return recipient;
  }

  /** {@return the latest end-to-end message identifier} */
  public Optional<String> getLatestE2eMessageUuid() {
    return latestE2eMessageUuid;
  }

  /** {@return the latest transmission identifier} */
  public Optional<String> getLatestE2eTransmissionId() {
    return latestE2eTransmissionId;
  }

  /** {@return the associated company when available} */
  public Optional<DocumentCompanyData> getCompany() {
    return company;
  }

  /** {@return the document's page in the eCourier portal} */
  public String getWebUrl() {
    return webUrl;
  }

  /** {@return when the document was created} */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** {@return when transmission completed} */
  public Optional<Instant> getTransmittedAt() {
    return transmittedAt;
  }

  /** {@return identifiers extracted from the business document} */
  public DocumentUblData getUbl() {
    return ubl;
  }

  /** {@return the document's validation results} */
  public DocumentValidationData getValidation() {
    return validation;
  }

  /** {@return delivery attempts for this document} */
  public List<DocumentAttemptData> getAttempts() {
    return attempts;
  }

  @Override
  public String toString() {
    return "DocumentData{id="
        + id
        + ", status="
        + status
        + ", channel="
        + channel
        + ", mode="
        + mode
        + ", direction="
        + direction
        + ", type="
        + type
        + ", submissionFormat="
        + submissionFormat
        + ", sender="
        + sender
        + ", recipient="
        + recipient
        + ", latestE2eMessageUuid="
        + latestE2eMessageUuid.orElse(null)
        + ", latestE2eTransmissionId="
        + latestE2eTransmissionId.orElse(null)
        + ", company="
        + company.orElse(null)
        + ", webUrl="
        + webUrl
        + ", createdAt="
        + createdAt
        + ", transmittedAt="
        + transmittedAt.orElse(null)
        + ", ubl="
        + ubl
        + ", validation="
        + validation
        + ", attempts="
        + attempts
        + "}";
  }
}
