package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;

final class FixtureCall {
  private static final Map<Class<?>, String> ERRORS =
      Map.ofEntries(
          Map.entry(NotFoundException.class, "not_found"),
          Map.entry(BadRequestException.class, "bad_request"),
          Map.entry(AuthenticationException.class, "authentication"),
          Map.entry(PaymentRequiredException.class, "payment_required"),
          Map.entry(GoneException.class, "gone"),
          Map.entry(ForbiddenException.class, "forbidden"),
          Map.entry(FailedDependencyException.class, "failed_dependency"),
          Map.entry(ValidationException.class, "validation"),
          Map.entry(RateLimitExceededException.class, "rate_limit_exceeded"),
          Map.entry(EcourierException.class, "api"),
          Map.entry(NetworkException.class, "network"),
          Map.entry(UnexpectedResponseException.class, "unexpected_response"),
          Map.entry(MissingResponseFieldException.class, "missing_response_field"),
          Map.entry(InvalidResponseFieldException.class, "invalid_response_field"),
          Map.entry(IllegalArgumentException.class, "invalid_argument"));

  private FixtureCall() {}

  static void run(Path root, JsonNode fixture) throws IOException {
    FixtureData.keys(
        fixture,
        "",
        "description",
        "outside_spec",
        "operation",
        "call",
        "exchanges",
        "expect",
        "request",
        "event",
        "webhook");
    if (fixture.has("webhook")) {
      WebhookFixture.run(root, fixture);
      return;
    }
    JsonNode expect = fixture.required("expect");
    FixtureData.keys(expect, "expect", "result", "error", "page", "items", "stream", "response");
    if (expect.size() > 1) {
      throw FixtureData.failure("expect");
    }
    try (var server = new ExchangeServer(root, fixture.required("exchanges"))) {
      var client =
          new EcourierClient(
              "test-api-key",
              EcourierClientOptions.builder()
                  .baseUrl(server.url())
                  .requestTimeout(Duration.ofSeconds(4))
                  .build());
      Object result = null;
      RuntimeException error = null;
      try {
        result = call(client, root, fixture);
      } catch (RuntimeException ex) {
        error = ex;
      }
      server.verify();
      if (result instanceof java.io.InputStream stream) {
        try (stream) {
          if (!expect.has("stream")) {
            throw FixtureData.failure(
                expect.isEmpty() ? "expect" : "expect." + expect.fieldNames().next());
          }
          if (!java.util.Arrays.equals(
              stream.readAllBytes(), FixtureData.file(root, expect.required("stream")))) {
            throw FixtureData.failure("expect.stream");
          }
        }
      } else {
        outcome(expect, result, error);
      }
    }
  }

  private static Object call(EcourierClient client, Path root, JsonNode fixture)
      throws IOException {
    if (fixture.has("request")) {
      return RequestCall.run(client, root, fixture.get("request"));
    }
    JsonNode call = fixture.path("call");
    FixtureData.keys(call, "call", "args", "raw", "page", "take");
    var args = new Arguments(root);

    String op = fixture.path("operation").asText();
    if (op.equals("lookupParticipant")) {
      return args.call(
          client.lookup(),
          call.path("raw").asBoolean() ? "get" : "findParticipant",
          call,
          "channel",
          "scheme",
          "participantId");
    }
    if (op.startsWith("participants.")) {
      return participants(client.participants(), args, op, call);
    }
    if (op.startsWith("documents.")) {
      return documents(client.documents(), args, op, call);
    }
    return companies(client.companies(), args, op, call);
  }

  private static Object companies(
      CompaniesResource companies, Arguments args, String op, JsonNode call) throws IOException {
    return switch (op) {
      case "companies.index" -> args.list(companies, call, CompaniesListOptions.class);
      case "companies.details" ->
          args.call(companies, call.path("raw").asBoolean() ? "get" : "find", call, "company");
      case "companies.create" -> args.call(companies, "create", call, "company");
      case "companies.update" -> args.call(companies, "update", call, "company", "data");
      case "companies.authorisation.pdf" ->
          args.call(companies, "submitAuthorisationPdf", call, "company", "data");
      case "companies.delete" -> args.call(companies, "delete", call, "company");
      default -> throw FixtureData.failure("operation");
    };
  }

  private static Object participants(
      ParticipantsResource resource, Arguments args, String op, JsonNode call) throws IOException {
    return switch (op) {
      case "participants.index" -> args.list(resource, call, ParticipantsListOptions.class);
      case "participants.details" ->
          args.call(resource, call.path("raw").asBoolean() ? "get" : "find", call, "participant");
      case "participants.create" -> args.call(resource, "create", call, "participant");
      case "participants.update" -> args.call(resource, "update", call, "participant", "data");
      case "participants.delete" -> args.call(resource, "delete", call, "participant");
      default -> throw FixtureData.failure("operation");
    };
  }

  private static Object documents(
      DocumentsResource resource, Arguments args, String op, JsonNode call) throws IOException {
    return switch (op) {
      case "documents.index" -> args.list(resource, call, DocumentsListOptions.class);
      case "documents.details" ->
          args.call(resource, call.path("raw").asBoolean() ? "get" : "find", call, "document");
      case "documents.send-json" ->
          args.callWithOptions(
              resource, "sendJson", call, DocumentsSendJsonOptions.class, "channel", "document");
      case "documents.send-xml" ->
          args.callWithOptions(
              resource,
              "sendXml",
              call,
              DocumentsSendXmlOptions.class,
              "xml",
              "channel",
              "senderScheme",
              "senderId",
              "recipientScheme",
              "recipientId");
      case "documents.get-xml" -> args.call(resource, "contentAsXml", call, "document");
      case "documents.get-html" ->
          args.withOptions(
              resource, "renderAsHtml", call, DocumentsRenderAsHtmlOptions.class, "locale");
      case "documents.get-pdf" ->
          args.withOptions(
              resource, "renderAsPdf", call, DocumentsRenderAsPdfOptions.class, "locale");
      case "documents.mark-delivered" ->
          args.withOptions(
              resource, "markDelivered", call, DocumentsMarkDeliveredOptions.class, "delivered");
      default -> throw FixtureData.failure("operation");
    };
  }

  private static void outcome(JsonNode expect, Object result, RuntimeException error)
      throws IOException {
    if (error != null) {
      secret(error, "test-api-key");
    }
    if (expect.isEmpty()) {
      if (error != null) {
        throw FixtureData.failure("expect");
      }
      return;
    }
    String kind = expect.fieldNames().next();
    String path = "expect." + kind;
    if (kind.equals("error")) {
      if (error == null) {
        throw FixtureData.failure(path);
      }
      error(expect.get(kind), error);
      return;
    }
    if (error != null) {
      throw FixtureData.failure(path);
    }
    if (kind.equals("response") && result instanceof HttpResponse<?> response) {
      response(path, expect.get(kind), response);
      return;
    }
    ResultComparison.compare(path, expect.get(kind), result);
  }

  static void secret(Exception ex, String secret) {
    if (!secret.isEmpty()
        && (ex.toString().contains(secret)
            || Objects.toString(ex.getMessage(), "").contains(secret))) {
      throw new AssertionError("Error exposed a credential");
    }
  }

  private static void response(String path, JsonNode expected, HttpResponse<?> actual)
      throws IOException {
    FixtureData.keys(expected, path, "status", "json");
    ResultComparison.compare(path + ".status", expected.required("status"), actual.statusCode());
    if (expected.has("json")) {
      if (!(actual.body() instanceof byte[] bytes)) {
        throw FixtureData.failure(path + ".json");
      }
      ResultComparison.compare(
          path + ".json", expected.get("json"), FixtureData.json(path + ".json", bytes));
    }
  }

  private static void error(JsonNode expected, RuntimeException ex) throws IOException {
    FixtureData.keys(
        expected,
        "expect.error",
        "type",
        "message",
        "status",
        "code",
        "response",
        "fields",
        "dataClass",
        "field",
        "retryAfter",
        "limit",
        "remaining",
        "resetsAt");
    for (var entry : expected.properties()) {
      String name = entry.getKey();
      String path = "expect.error." + name;
      Object value =
          switch (name) {
            case "type" -> ERRORS.get(ex.getClass());
            case "message" -> ex.getMessage();
            case "code" -> ResultComparison.member(ex, "errorCode");
            case "fields" -> ResultComparison.member(ex, "errors");
            default -> ResultComparison.member(ex, name);
          };
      if (value == null) {
        throw FixtureData.failure(path);
      }
      if (value instanceof HttpResponse<?> reply) {
        response(path, entry.getValue(), reply);
      } else {
        ResultComparison.compare(path, entry.getValue(), value);
      }
    }
  }
}
