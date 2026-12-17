package io.ecourier.sdk;

import java.util.Optional;

/** Identifiers extracted from a UBL document. */
public final class DocumentListUblData {
  private final Optional<String> id;
  private final Optional<String> uuid;

  DocumentListUblData(Fields fields) {
    id = fields.optional("id", Fields::string);
    uuid = fields.optional("uuid", Fields::string);
  }

  /** {@return the business document number} */
  public Optional<String> getId() {
    return id;
  }

  /** {@return the document UUID} */
  public Optional<String> getUuid() {
    return uuid;
  }

  @Override
  public String toString() {
    return "DocumentListUblData{id=" + id.orElse(null) + ", uuid=" + uuid.orElse(null) + "}";
  }
}
