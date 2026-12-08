package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

final class ExchangeServer implements AutoCloseable {
  private final Path root;
  private final JsonNode exchanges;
  private final HttpServer server;
  private final AtomicInteger count = new AtomicInteger();
  private final AtomicReference<Throwable> failure = new AtomicReference<>();

  ExchangeServer(Path root, JsonNode exchanges) throws IOException {
    this.root = root;
    this.exchanges = exchanges;
    server =
        HttpServer.create(
            new InetSocketAddress(java.net.InetAddress.getByAddress(new byte[] {127, 0, 0, 1}), 0),
            0);
    server.createContext("/", this::handle);
    server.start();
  }

  String url() {
    return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
  }

  private void handle(HttpExchange exchange) throws IOException {
    try (exchange) {
      int index = count.getAndIncrement();
      String path = "exchanges[" + index + "]";
      try {
        if (index >= exchanges.size()) {
          throw FixtureData.failure(path);
        }
        JsonNode pair = exchanges.get(index);
        FixtureData.keys(pair, path, "request", "response");
        checkRequest(path + ".request", pair.required("request"), exchange);
        reply(path + ".response", pair.required("response"), exchange);
      } catch (AssertionError | RuntimeException | IOException ex) {
        failure.compareAndSet(null, ex);
        try {
          exchange.sendResponseHeaders(500, -1);
        } catch (IOException ignored) { // A partial reply may already have closed the socket.
        }
      }
    }
  }

  private void checkRequest(String path, JsonNode request, HttpExchange exchange)
      throws IOException {
    FixtureData.keys(request, path, "path", "method", "query", "headers", "json", "body", "form");
    check(
        path + ".method", request.required("method").asText().equals(exchange.getRequestMethod()));
    var uri = exchange.getRequestURI();
    check(
        path + ".path",
        segments("/v1" + request.required("path").asText()).equals(segments(uri.getRawPath())));
    check(path + ".query", query(uri.getRawQuery()).equals(expectedQuery(request.path("query"))));
    var headers = exchange.getRequestHeaders();
    check(path + ".headers", "Bearer test-api-key".equals(headers.getFirst("Authorization")));
    request
        .path("headers")
        .properties()
        .forEach(
            entry -> {
              String actual = headers.getFirst(entry.getKey());
              JsonNode value = entry.getValue();
              check(
                  path + ".headers",
                  actual != null
                      && (value.isObject()
                          ? actual.matches(value.required("matches").asText())
                          : actual.equals(value.textValue())));
            });
    byte[] body = exchange.getRequestBody().readAllBytes();
    checkBody(path, request, body, headers.getFirst("Content-Type"));
  }

  private void checkBody(String path, JsonNode request, byte[] body, String contentType)
      throws IOException {
    if (request.has("json")) {
      check(path + ".json", request.get("json").equals(FixtureData.json(path + ".json", body)));
      return;
    }
    if (request.has("form")) {
      check(path + ".form", FormComparison.matches(root, request.get("form"), contentType, body));
      return;
    }
    if (!request.has("body")
        && body.length > 0
        && contentType != null
        && contentType.contains("json")) {
      throw FixtureData.failure(path + ".json");
    }
    byte[] expected =
        request.has("body") ? FixtureData.file(root, request.get("body")) : new byte[0];
    check(path + ".body", Arrays.equals(body, expected));
  }

  private static void check(String path, boolean condition) {
    if (!condition) {
      throw FixtureData.failure(path);
    }
  }

  private static List<String> segments(String path) {
    return Arrays.stream(path.split("/", -1))
        .map(segment -> decode(segment.replace("+", "%2B")))
        .toList();
  }

  static String decode(String part) {
    return URLDecoder.decode(part, StandardCharsets.UTF_8);
  }

  private static Map<String, List<String>> query(String query) {
    var values = new LinkedHashMap<String, List<String>>();
    if (query != null && !query.isEmpty()) {
      for (String part : query.split("&", -1)) {
        String[] pair = part.split("=", 2);
        values
            .computeIfAbsent(decode(pair[0]), unused -> new ArrayList<>())
            .add(pair.length == 2 ? decode(pair[1]) : "");
      }
    }
    return values;
  }

  private static Map<String, List<String>> expectedQuery(JsonNode query) {
    var values = new LinkedHashMap<String, List<String>>();
    query
        .properties()
        .forEach(
            entry -> {
              var list = new ArrayList<String>();
              JsonNode node = entry.getValue();
              if (node.isArray()) {
                node.forEach(item -> list.add(item.asText()));
              } else {
                list.add(node.asText());
              }
              values.put(entry.getKey(), list);
            });
    return values;
  }

  private void reply(String path, JsonNode reply, HttpExchange exchange) throws IOException {
    FixtureData.keys(reply, path, "disconnect", "cut_off", "status", "headers", "json", "body");
    if (reply.path("disconnect").asBoolean()) {
      return;
    }
    byte[] body = body(reply);
    if (reply.has("json")) {
      exchange.getResponseHeaders().set("Content-Type", "application/json");
    }
    reply
        .path("headers")
        .properties()
        .forEach(
            entry -> exchange.getResponseHeaders().set(entry.getKey(), entry.getValue().asText()));
    exchange.sendResponseHeaders(
        reply.required("status").asInt(), body.length == 0 ? -1 : body.length);
    if (body.length != 0) {
      exchange
          .getResponseBody()
          .write(body, 0, reply.path("cut_off").asBoolean() ? body.length / 2 : body.length);
      // Flush the partial reply before the fixed-length stream rejects an early close.
      exchange.getResponseBody().flush();
    }
  }

  private byte[] body(JsonNode reply) throws IOException {
    if (reply.has("json")) {
      return FixtureData.JSON.writeValueAsBytes(reply.get("json"));
    }
    return reply.has("body") ? FixtureData.file(root, reply.get("body")) : new byte[0];
  }

  void verify() {
    Throwable problem = failure.get();
    if (problem instanceof AssertionError mismatch) {
      throw mismatch;
    }
    if (problem != null) {
      throw new AssertionError(problem);
    }
    if (count.get() != exchanges.size()) {
      throw FixtureData.failure("exchanges[" + count.get() + "]");
    }
  }

  @Override
  public void close() {
    server.stop(0);
  }
}
