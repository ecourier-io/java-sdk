package io.ecourier.sdk;

/**
 * A document notification. In an event older than a document field, a required reference can be
 * null, an optional field can be empty, and a missing list has no items.
 */
public final class DocumentWebhook extends WebhookEvent {
  private final DocumentData document;

  DocumentWebhook(Fields fields, WebhookEventType event, DocumentData document) {
    super(fields, event);
    this.document = document;
  }

  /** {@return the document snapshot at the time of the event} */
  public DocumentData getDocument() {
    return document;
  }
}
