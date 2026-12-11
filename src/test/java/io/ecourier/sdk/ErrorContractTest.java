package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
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
              : assertThrows(UnexpectedResponseException.class, () -> companies.find("id"));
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
  void decodingErrorsRequireTheOriginalResponse() {
    assertThrows(
        NullPointerException.class,
        () -> new UnexpectedResponseException("unreadable", null, null));
    assertThrows(
        NullPointerException.class,
        () -> new MissingResponseFieldException("Order", "reference", null));
    assertThrows(
        NullPointerException.class,
        () -> new InvalidResponseFieldException("Order", "reference", null, null));
  }

  @Test
  void constructsEveryApiErrorWithItsMembers() throws Exception {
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
              new RateLimitExceededException("message", response, "code"),
              validation)) {
        assertEquals("message", error.getMessage());
        assertEquals(Optional.of("code"), error.getErrorCode());
        assertEquals(200, error.getStatus());
        assertSame(response, error.getResponse());
      }
      assertEquals(Map.of("name", List.of("missing")), validation.getErrors());
      assertEquals(
          Optional.empty(), new NotFoundException("message", response, null).getErrorCode());
    }
  }

  @Test
  void constructsARateLimitErrorFromTheHeadersOfItsResponse() throws Exception {
    try (var api =
        new LocalApi(
            exchange -> {
              var headers = exchange.getResponseHeaders();
              headers.set("Retry-After", "42");
              headers.set("X-RateLimit-Limit", "300");
              headers.set("X-RateLimit-Remaining", "7");
              headers.set("X-RateLimit-Reset", "1796979642");
              LocalApi.reply(exchange, 200, "bytes");
            })) {
      var error =
          new RateLimitExceededException("slow down", api.client().request("GET", "/local"), null);
      assertEquals(Optional.of(42), error.getRetryAfter());
      assertEquals(Optional.of(300), error.getLimit());
      assertEquals(Optional.of(7), error.getRemaining());
      assertEquals(Optional.of(Instant.parse("2026-12-11T09:00:42Z")), error.getResetsAt());
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"", "-1", "+1", "1.0", "1e3", "0x10", "4 2", "99999999999999999999999999"})
  void rateLimitMembersAreEmptyForUnreadableHeaders(String value) throws Exception {
    try (var api =
        new LocalApi(
            exchange -> {
              var headers = exchange.getResponseHeaders();
              headers.set("Retry-After", value);
              headers.set("X-RateLimit-Reset", value);
              LocalApi.reply(exchange, 429, "{}");
            })) {
      var client = api.client();
      var error =
          assertThrows(RateLimitExceededException.class, () -> client.request("GET", "/local"));
      assertEquals(Optional.empty(), error.getRetryAfter());
      assertEquals(Optional.empty(), error.getLimit());
      assertEquals(Optional.empty(), error.getResetsAt());
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"Retry-After", "X-RateLimit-Limit", "X-RateLimit-Remaining", "X-RateLimit-Reset"})
  void onlyTheOutOfRangeRateLimitMemberIsEmpty(String oversizedHeader) throws Exception {
    long lastSecond = Instant.MAX.getEpochSecond();
    String oversized =
        Long.toString(
            oversizedHeader.equals("X-RateLimit-Reset")
                ? lastSecond + 1
                : (long) Integer.MAX_VALUE + 1);
    try (var api =
        new LocalApi(
            exchange -> {
              var headers = exchange.getResponseHeaders();
              headers.set("Retry-After", Integer.toString(Integer.MAX_VALUE));
              headers.set("X-RateLimit-Limit", Integer.toString(Integer.MAX_VALUE));
              headers.set("X-RateLimit-Remaining", Integer.toString(Integer.MAX_VALUE));
              headers.set("X-RateLimit-Reset", Long.toString(lastSecond));
              headers.set(oversizedHeader, oversized);
              LocalApi.reply(exchange, 429, "{}");
            })) {
      var client = api.client();
      var error =
          assertThrows(RateLimitExceededException.class, () -> client.request("GET", "/local"));
      assertEquals(429, error.getStatus());
      assertEquals(
          Optional.of(oversized), error.getResponse().headers().firstValue(oversizedHeader));
      var atMax = Optional.of(Integer.MAX_VALUE);
      assertEquals(
          oversizedHeader.equals("Retry-After") ? Optional.empty() : atMax, error.getRetryAfter());
      assertEquals(
          oversizedHeader.equals("X-RateLimit-Limit") ? Optional.empty() : atMax, error.getLimit());
      assertEquals(
          oversizedHeader.equals("X-RateLimit-Remaining") ? Optional.empty() : atMax,
          error.getRemaining());
      assertEquals(
          oversizedHeader.equals("X-RateLimit-Reset")
              ? Optional.empty()
              : Optional.of(Instant.ofEpochSecond(lastSecond)),
          error.getResetsAt());
    }
  }

  @Test
  void constructsEveryOtherErrorWithItsMembers() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, "bytes"))) {
      HttpResponse<byte[]> response = api.client().request("GET", "/local");
      var cause = new IllegalStateException("cause");
      var unexpected = new UnexpectedResponseException("unreadable", response, cause);
      assertEquals("unreadable", unexpected.getMessage());
      assertSame(response, unexpected.getResponse());
      assertSame(cause, unexpected.getCause());
      var network = new NetworkException("offline", cause);
      assertSame(cause, network.getCause());
      assertEquals("offline", network.getMessage());
      var missing = new MissingResponseFieldException("Order", "reference", response);
      assertEquals("Order", missing.getDataClass());
      assertEquals("reference", missing.getField());
      assertSame(response, missing.getResponse());
      var invalid = new InvalidResponseFieldException("Order", "total", response, cause);
      assertEquals("Order", invalid.getDataClass());
      assertEquals("total", invalid.getField());
      assertSame(response, invalid.getResponse());
      assertSame(cause, invalid.getCause());
    }
  }

  @Test
  void fieldErrorsAreUnexpectedResponsesAndNotApiErrors() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, "bytes"))) {
      HttpResponse<byte[]> response = api.client().request("GET", "/local");
      List<RuntimeException> errors =
          List.of(
              new MissingResponseFieldException("Order", "reference", response),
              new InvalidResponseFieldException("Order", "total", response, null));
      for (RuntimeException error : errors) {
        assertInstanceOf(UnexpectedResponseException.class, error);
        assertFalse(error instanceof EcourierException);
      }
      assertEquals("Missing Order field reference", errors.get(0).getMessage());
      assertEquals("Invalid Order field total", errors.get(1).getMessage());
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
  void malformedJsonKeepsTheParserCauseAndTheBytesWithoutPrintingThem() throws Exception {
    String body = "{\"name\": \"Sensitive Trading\", \"contact\": sensitive@example.org}";
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, body))) {
      var client = api.client();
      var error =
          assertThrows(UnexpectedResponseException.class, () -> client.companies().find("acme"));
      assertEquals(UnexpectedResponseException.class, error.getClass());
      var cause = assertInstanceOf(IllegalArgumentException.class, error.getCause());
      assertEquals("Invalid JSON", cause.getMessage());
      String printed = printed(error);
      assertTrue(printed.contains("Caused by: java.lang.IllegalArgumentException: Invalid JSON"));
      assertFalse(printed.toLowerCase(java.util.Locale.ROOT).contains("sensitive"));
      assertArrayEquals(body.getBytes(StandardCharsets.UTF_8), error.getResponse().body());
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"73737373", "\"7373-02-30T12:00:00Z\"", "\"yesterday 7373\""})
  void invalidFieldErrorNamesTheFieldAndNeverTheValue(String value) throws Exception {
    String body =
        "{\"id\":\"1\",\"name\":\"Acme\",\"mode\":\"Live\",\"company_no\":\"1\","
            + "\"created_at\":"
            + value
            + "}";
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, body))) {
      var client = api.client();
      var error =
          assertThrows(InvalidResponseFieldException.class, () -> client.companies().find("acme"));
      assertEquals("CompanyData", error.getDataClass());
      assertEquals("created_at", error.getField());
      assertEquals("Invalid CompanyData field created_at", error.getMessage());
      assertNotNull(error.getCause());
      assertFalse(printed(error).contains(value.replace("\"", "")));
      assertArrayEquals(body.getBytes(StandardCharsets.UTF_8), error.getResponse().body());
    }
  }

  private static String printed(Throwable error) {
    var text = new StringWriter();
    error.printStackTrace(new PrintWriter(text));
    return text.toString();
  }

  @Test
  void nestedResponseIsUnexpected() throws Exception {
    try (var api = new LocalApi(exchange -> LocalApi.reply(exchange, 200, deep()))) {
      var client = api.client();
      var error =
          assertThrows(UnexpectedResponseException.class, () -> client.companies().find("acme"));
      assertEquals(UnexpectedResponseException.class, error.getClass());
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
    String text = printed(error);
    assertTrue(text.contains("Caused by: java.io.IOException: remote closed"));
    assertTrue(text.contains("at " + getClass().getName()));
  }
}
