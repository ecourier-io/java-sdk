package io.ecourier.sdk;

import java.time.Instant;
import java.util.Optional;

/** One attempt to transmit a document. */
public final class DocumentAttemptData {
  private final DocumentAttemptStatus status;
  private final Optional<String> errorMessage;
  private final String e2eMessageUuid;
  private final Optional<String> e2eTransmissionId;
  private final Instant createdAt;

  DocumentAttemptData(Fields fields) {
    status = fields.required("status", value -> DocumentAttemptStatus.of(Fields.string(value)));
    errorMessage = fields.optional("error_message", Fields::string);
    e2eMessageUuid = fields.required("e2e_message_uuid", Fields::string);
    e2eTransmissionId = fields.optional("e2e_transmission_id", Fields::string);
    createdAt = fields.required("created_at", Fields::instant);
  }

  /** {@return the result of this attempt} */
  public DocumentAttemptStatus getStatus() {
    return status;
  }

  /** {@return the reported transmission error} */
  public Optional<String> getErrorMessage() {
    return errorMessage;
  }

  /** {@return the end-to-end message identifier} */
  public String getE2eMessageUuid() {
    return e2eMessageUuid;
  }

  /** {@return the end-to-end transmission identifier} */
  public Optional<String> getE2eTransmissionId() {
    return e2eTransmissionId;
  }

  /** {@return when the attempt was created} */
  public Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public String toString() {
    return "DocumentAttemptData{status="
        + status
        + ", errorMessage="
        + errorMessage.orElse(null)
        + ", e2eMessageUuid="
        + e2eMessageUuid
        + ", e2eTransmissionId="
        + e2eTransmissionId.orElse(null)
        + ", createdAt="
        + createdAt
        + "}";
  }
}
