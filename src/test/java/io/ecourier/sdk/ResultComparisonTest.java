package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ResultComparisonTest {
  private static final String PAYLOAD = "{\"count\":7,\"rate\":1.5000000000000000001}";

  private static Object payload() {
    String body = "{\"event\":\"Future.Event\",\"event_id\":\"1\",\"payload\":" + PAYLOAD + "}";
    var event = WebhookEventFactory.fromRequestBody(body.getBytes(StandardCharsets.UTF_8));
    return assertInstanceOf(UnknownWebhook.class, event).getPayload().orElseThrow();
  }

  @Test
  void comparesWebhookNumbersByExactValue() throws Exception {
    ResultComparison.compare("payload", FixtureData.YAML.readTree(PAYLOAD), payload());
  }

  @ParameterizedTest
  @ValueSource(strings = {"rate: 1.5000000000000000002", "rate: '1.5000000000000000001'"})
  void rejectsDifferentWebhookValues(String yaml) throws Exception {
    var expected = FixtureData.YAML.readTree(yaml);
    var actual = payload();
    var error =
        assertThrows(
            FixtureData.Mismatch.class,
            () -> ResultComparison.compare("payload", expected, actual));
    assertEquals("payload.rate", error.getMessage());
  }
}
