package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

final class WebhookFixture {
  private WebhookFixture() {}

  static void run(Path root, JsonNode fixture) throws IOException {
    var webhook = fixture.required("webhook");
    FixtureData.keys(webhook, "webhook", "body", "signature", "secret");
    var expected = fixture.required("expect");
    FixtureData.keys(expected, "expect", "verify", "parse");
    var body = FixtureData.file(root, webhook.required("body"));
    String secret = webhook.required("secret").textValue();
    boolean verified =
        WebhookSignature.verify(body, webhook.required("signature").textValue(), secret);
    ResultComparison.compare("expect.verify", expected.required("verify"), verified);
    if (expected.has("parse")) {
      parse(body, secret, expected.get("parse"));
    }
  }

  private static void parse(byte[] body, String secret, JsonNode expected) {
    FixtureData.keys(expected, "expect.parse", "error", "class", "event", "fields");
    WebhookEvent event;
    try {
      event = WebhookEventFactory.fromRequestBody(body);
    } catch (IllegalArgumentException ex) {
      FixtureCall.secret(ex, secret);
      FixtureCall.secret(ex, "test-api-key");
      if (!expected.path("error").asText().equals("invalid_argument")) {
        throw FixtureData.failure("expect.parse.error");
      }
      return;
    }
    if (expected.has("error")) {
      throw FixtureData.failure("expect.parse.error");
    }
    String kind = event instanceof DocumentWebhook ? "DocumentWebhook" : "UnknownWebhook";
    ResultComparison.compare("expect.parse.class", expected.required("class"), kind);
    String name =
        expected
            .required("event")
            .textValue()
            .replaceAll("([a-z])([A-Z])", "$1_$2")
            .toUpperCase(Locale.ROOT);
    if (!event.getEvent().name().equals(name)) {
      throw FixtureData.failure("expect.parse.event");
    }
    expected
        .required("fields")
        .properties()
        .forEach(
            entry ->
                ResultComparison.compare(
                    "expect.parse.fields." + entry.getKey(),
                    entry.getValue(),
                    member(event, entry.getKey())));
  }

  private static Object member(WebhookEvent event, String field) {
    if (field.equals("payload")) {
      if (event instanceof DocumentWebhook known) {
        return Map.of("document", known.getDocument());
      }
      if (event instanceof UnknownWebhook unknown) {
        return unknown.getPayload();
      }
    }
    if (field.equals("event")) {
      if (event instanceof UnknownWebhook unknown) {
        return unknown.getEventName();
      }
      return java.util.Arrays.stream(event.getEvent().name().split("_", -1))
          .map(word -> word.substring(0, 1) + word.substring(1).toLowerCase(Locale.ROOT))
          .collect(java.util.stream.Collectors.joining("."));
    }
    return ResultComparison.member(event, field);
  }
}
