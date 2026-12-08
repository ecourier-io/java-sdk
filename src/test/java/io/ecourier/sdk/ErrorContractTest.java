package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ErrorContractTest {
  @ParameterizedTest
  @ValueSource(ints = {200, 422})
  void responseBearingExceptionsRejectSerialization(int status) throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, status, "unexpected"))) {
      var companies = api.client().companies();
      RuntimeException error =
          status == 422
              ? assertThrows(ValidationException.class, () -> companies.find("id"))
              : assertThrows(InvalidResponseException.class, () -> companies.find("id"));
      try (var output = new java.io.ObjectOutputStream(java.io.OutputStream.nullOutputStream())) {
        var refusal =
            assertThrows(java.io.NotSerializableException.class, () -> output.writeObject(error));
        assertEquals(error.getClass().getName(), refusal.getMessage());
      }
    }
  }

  @Test
  void mergesMessagesForRedactedValidationFieldNames() throws Exception {
    String body =
        """
        {"errors":{"fields.local-token":["first local-token"],"fields.[redacted]":["second"]}}
        """;
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 422, body))) {
      var client = api.client();
      var error = assertThrows(ValidationException.class, () -> client.request("POST", "/check"));
      assertEquals(
          Map.of("fields.[redacted]", List.of("first [redacted]", "second")), error.getErrors());
      assertArrayEquals(body.getBytes(StandardCharsets.UTF_8), error.getResponse().body());
    }
  }

  @Test
  void failedDownloadRetainsHttpResponseMetadata() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 404, "missing"))) {
      var client = api.client();
      var error = assertThrows(NotFoundException.class, () -> client.documents().renderAsPdf("id"));
      var response = error.getResponse();
      assertEquals(404, response.statusCode());
      assertEquals("/v1/documents/id/pdf", response.uri().getPath());
      assertArrayEquals("missing".getBytes(StandardCharsets.UTF_8), response.body());
      // Use the public method when available while compiling this test for Java 17.
      if (Runtime.version().feature() >= 25) {
        var label = HttpResponse.class.getMethod("connectionLabel").invoke(response);
        assertTrue(assertInstanceOf(Optional.class, label).isPresent());
      }
    }
  }

  @Test
  void decodingErrorRequiresTheOriginalResponse() {
    assertThrows(
        NullPointerException.class, () -> new InvalidResponseException("unreadable", null, null));
  }

  @Test
  void constructsEveryErrorWithItsMembers() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, "bytes"))) {
      HttpResponse<byte[]> response = api.client().request("GET", "/local");
      var validation =
          new ValidationException("message", response, "code", Map.of("name", List.of("missing")));
      for (var error :
          List.of(
              new EcourierException("message", response, "code"),
              new AuthenticationException("message", response, "code"),
              new BadRequestException("message", response, "code"),
              new PaymentRequiredException("message", response, "code"),
              new ForbiddenException("message", response, "code"),
              new NotFoundException("message", response, "code"),
              new GoneException("message", response, "code"),
              new FailedDependencyException("message", response, "code"),
              validation)) {
        assertEquals("message", error.getMessage());
        assertEquals(Optional.of("code"), error.getErrorCode());
        assertEquals(200, error.getStatus());
        assertSame(response, error.getResponse());
      }
      assertEquals(Map.of("name", List.of("missing")), validation.getErrors());
      var cause = new IllegalStateException("cause");
      var invalid = new InvalidResponseException("unreadable", response, cause);
      assertEquals("unreadable", invalid.getMessage());
      assertSame(response, invalid.getResponse());
      assertSame(cause, invalid.getCause());
      var network = new NetworkException("offline", cause);
      assertSame(cause, network.getCause());
      assertEquals("offline", network.getMessage());
      var missing = new MissingResponseFieldException("Order", "reference");
      assertEquals("Order", missing.getDataClass());
      assertEquals("reference", missing.getField());
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"errors\":false}"})
  void validationErrorsCanBeEmpty(String body) throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 422, body))) {
      var client = api.client();
      var ex = assertThrows(ValidationException.class, () -> client.request("POST", "/validate"));
      assertTrue(ex.getErrors().isEmpty());
    }
  }

  @Test
  void parsingFailureKeepsCauseAndHidesBody() throws Exception {
    String body = "sensitive data returned by proxy";
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, body))) {
      var client = api.client();
      var error =
          assertThrows(InvalidResponseException.class, () -> client.companies().find("acme"));
      assertNotNull(error.getCause());
      assertFalse(error.getMessage().contains(body));
    }
  }

  @Test
  void nestedResponseIsInvalid() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, deep()))) {
      var client = api.client();
      assertThrows(InvalidResponseException.class, () -> client.companies().find("acme"));
    }
  }

  @Test
  void nestedWebhookIsAnArgumentError() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            WebhookEventFactory.fromRequestBody(
                deep().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
  }

  @Test
  void nestedErrorStillUsesStatus() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 403, deep()))) {
      var client = api.client();
      assertEquals(
          "Request failed with status 403.",
          assertThrows(ForbiddenException.class, () -> client.request("GET", "/details"))
              .getMessage());
    }
  }

  private static String deep() {
    return "[".repeat(512) + "null" + "]".repeat(512);
  }

  @Test
  void networkErrorPrintsStackAndCause() {
    var cause = new java.io.IOException("remote closed");
    var error = new NetworkException("Read failed", cause);
    var text = new StringWriter();
    error.printStackTrace(new PrintWriter(text));
    assertTrue(text.toString().contains("Caused by: java.io.IOException: remote closed"));
    assertTrue(text.toString().contains("at " + getClass().getName()));
  }
}
