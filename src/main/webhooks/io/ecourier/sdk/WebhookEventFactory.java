package io.ecourier.sdk;

import java.util.Map;

/** Parses webhook request bodies after the application has verified the signature. */
public final class WebhookEventFactory {
  private WebhookEventFactory() {}

  /**
   * Reads a document event or preserves an unknown event for the caller.
   *
   * @param body the original UTF-8 bytes of the webhook
   * @return the typed event
   * @throws IllegalArgumentException when the body cannot be read as an event
   */
  public static WebhookEvent fromRequestBody(byte[] body) {
    Object parsed = JsonReader.parse(body);
    if (!(parsed instanceof Map<?, ?> object)) {
      throw new IllegalArgumentException("Expected a webhook object");
    }
    var fields = Fields.event(object, "WebhookEvent");
    String name = Fields.string(object.get("event"));
    var type = WebhookEventType.read(name);
    if (type == WebhookEventType.UNKNOWN) {
      return new UnknownWebhook(fields, name, object.get("payload"));
    }
    if (!(object.get("payload") instanceof Map<?, ?> payload)) {
      throw new IllegalArgumentException("Expected a document payload");
    }
    return new DocumentWebhook(
        fields, type, new DocumentData(Fields.event(payload.get("document"), "DocumentData")));
  }
}
