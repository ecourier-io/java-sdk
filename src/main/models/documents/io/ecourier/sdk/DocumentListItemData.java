package io.ecourier.sdk;

import java.time.Instant;
import java.util.Optional;

/** A document in a page of search results. */
public final class DocumentListItemData {
  private final String id;
  private final DocumentStatus status;
  private final Channel channel;
  private final Direction direction;
  private final DocumentType type;
  private final Instant createdAt;
  private final Optional<DocumentCompanyData> company;
  private final DocumentListUblData ubl;
  private final String webUrl;

  DocumentListItemData(Fields fields) {
    id = fields.required("id", Fields::string);
    status = fields.required("status", value -> DocumentStatus.of(Fields.string(value)));
    channel = fields.required("channel", value -> Channel.of(Fields.string(value)));
    direction = fields.required("direction", value -> Direction.of(Fields.string(value)));
    type = fields.required("type", value -> DocumentType.of(Fields.string(value)));
    createdAt = fields.required("created_at", Fields::instant);
    company =
        fields.optional(
            "company", fields.model(DocumentCompanyData.class, DocumentCompanyData::new));
    ubl = fields.required("ubl", fields.model(DocumentListUblData.class, DocumentListUblData::new));
    webUrl = fields.required("web_url", Fields::string);
  }

  /** {@return the document identifier} */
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

  /** {@return whether the document was sent or received} */
  public Direction getDirection() {
    return direction;
  }

  /** {@return the kind of business document} */
  public DocumentType getType() {
    return type;
  }

  /** {@return when the document was created} */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** {@return the associated company when available} */
  public Optional<DocumentCompanyData> getCompany() {
    return company;
  }

  /** {@return the identifiers in the business document} */
  public DocumentListUblData getUbl() {
    return ubl;
  }

  /** {@return the document's page in the eCourier portal} */
  public String getWebUrl() {
    return webUrl;
  }

  @Override
  public String toString() {
    return "DocumentListItemData{id="
        + id
        + ", status="
        + status
        + ", channel="
        + channel
        + ", direction="
        + direction
        + ", type="
        + type
        + ", createdAt="
        + createdAt
        + ", company="
        + company.orElse(null)
        + ", ubl="
        + ubl
        + ", webUrl="
        + webUrl
        + "}";
  }
}
