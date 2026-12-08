package io.ecourier.sdk;

import java.util.Optional;

/** A notification whose event name is new to this SDK. */
public final class UnknownWebhook extends WebhookEvent {
  private final String eventName;
  private final Optional<Object> payload;

  UnknownWebhook(Fields fields, String eventName, Object payload) {
    super(fields, WebhookEventType.UNKNOWN);
    this.eventName = eventName;
    this.payload = Optional.ofNullable(payload);
  }

  /** {@return the event name exactly as sent} */
  public String getEventName() {
    return eventName;
  }

  /** {@return the immutable JSON payload, empty for JSON null or an absent payload} */
  public Optional<Object> getPayload() {
    return payload;
  }
}
