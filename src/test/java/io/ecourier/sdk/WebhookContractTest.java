package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class WebhookContractTest {
  @Test
  void comparesSignaturesWithTheJdkConstantTimePrimitive() throws Exception {
    try (var input = WebhookSignature.class.getResourceAsStream("WebhookSignature.class")) {
      assertNotNull(input);
      String constants = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
      assertTrue(constants.contains("java/security/MessageDigest"));
      assertTrue(constants.contains("isEqual"));
    }
  }

  @Test
  void olderWebhookLeavesFieldsEmpty() {
    String body =
        "{\"event\":\"Document.Send.Created\",\"event_id\":\"delivery\","
            + "\"payload\":{\"document\":{}}}";
    var event =
        assertInstanceOf(
            DocumentWebhook.class,
            WebhookEventFactory.fromRequestBody(body.getBytes(StandardCharsets.UTF_8)));
    assertTrue(event.getDocument().getAttempts().isEmpty());
    assertTrue(event.getDocument().getCompany().isEmpty());
    assertNull(event.getDocument().getWebUrl());
    assertTrue(event.getOccurredAt().isEmpty());
  }
}
