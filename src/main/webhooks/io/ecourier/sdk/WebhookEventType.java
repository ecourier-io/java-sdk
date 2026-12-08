package io.ecourier.sdk;

/** The kind of notification received. */
public enum WebhookEventType {
  /** An outgoing document was created. */
  DOCUMENT_SEND_CREATED("Document.Send.Created"),
  /** An outgoing document was delivered. */
  DOCUMENT_SEND_DELIVERED("Document.Send.Delivered"),
  /** An outgoing document failed. */
  DOCUMENT_SEND_FAILED("Document.Send.Failed"),
  /** An incoming document was created. */
  DOCUMENT_RECEIVE_CREATED("Document.Receive.Created"),
  /** An incoming document is ready. */
  DOCUMENT_RECEIVE_READY("Document.Receive.Ready"),
  /** An incoming document was marked delivered. */
  DOCUMENT_RECEIVE_DELIVERED("Document.Receive.Delivered"),
  /** An event introduced after this version of the SDK. */
  UNKNOWN("Unknown");
  private final String wire;

  WebhookEventType(String wire) {
    this.wire = wire;
  }

  static WebhookEventType read(String name) {
    for (WebhookEventType type : values()) {
      if (type.wire.equals(name)) {
        return type;
      }
    }
    return UNKNOWN;
  }
}
