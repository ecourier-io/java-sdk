package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WireTextTest {
  @ParameterizedTest
  @ValueSource(strings = {"Café", " padded", "padded\t"})
  void rejectsHeadersThatWouldChangeOnTheWire(String value) throws Exception {
    var calls = new AtomicInteger();
    try (var api = countingServer(calls)) {
      var client = api.client();
      var options = RequestOptions.builder().headers(Map.of("X-Name", value)).build();
      var error =
          assertThrows(
              IllegalArgumentException.class, () -> client.request("GET", "/check", options));
      assertEquals(
          "Request header X-Name cannot be sent with that name or value", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"X Example", "Hοst", "Hoſt", ""})
  void refusesMalformedHeaderNamesWithoutEchoingInput(String name) throws Exception {
    var calls = new AtomicInteger();
    try (var api = countingServer(calls)) {
      var client = api.client();
      var request = RequestOptions.builder().headers(Map.of(name, "example")).build();
      var error =
          assertThrows(
              IllegalArgumentException.class, () -> client.request("GET", "/headers", request));
      assertEquals("Request header name must be an HTTP token", error.getMessage());
      assertNull(error.getCause());
      assertEquals(0, calls.get());
    }
  }

  @Test
  void preservesUnicodeSpellingInRawAndTypedTargets() throws Exception {
    try (var api =
        new LocalApi(
            exchange -> LocalApi.reply(exchange, 200, exchange.getRequestURI().toString()))) {
      String decomposed = "cafe\u0301";
      String encoded = "cafe%CC%81";
      var options = EcourierClientOptions.builder().baseUrl(api.url() + "/" + decomposed).build();
      var client = new EcourierClient("local", options);
      var query = RequestOptions.builder().query(Map.of("name", List.of(decomposed))).build();
      var raw =
          client.request("GET", "/a%2Fb/" + decomposed + "?name=" + decomposed + "&tag=%2B", query);
      assertEquals(
          "/v1/" + encoded + "/a%2Fb/" + encoded + "?name=" + encoded + "&tag=%2B&name=" + encoded,
          new String(raw.body(), StandardCharsets.US_ASCII));
      var typed = client.companies().get(decomposed);
      assertEquals(
          "/v1/" + encoded + "/companies/" + encoded,
          new String(typed.body(), StandardCharsets.US_ASCII));
    }
  }

  @Test
  void rejectsUnrepresentableXmlIdentifierBeforeSubmission() throws Exception {
    var calls = new AtomicInteger();
    try (var api = countingServer(calls)) {
      var documents = api.client().documents();
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  documents.sendXml(
                      new byte[0],
                      Channel.PEPPOL,
                      IdentifierScheme.GLN,
                      "Café",
                      IdentifierScheme.GLN,
                      "123"));
      assertEquals(
          "Request header Ecourier-Sender-Id cannot be sent with that name or value",
          error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @Test
  void preservesInteriorHeaderWhitespace() throws Exception {
    String value = "first\tmiddle last";
    // HttpServer's parsed headers normalize tabs to spaces. Inspect the HTTP/1.1 bytes instead.
    var loopback = InetAddress.getByAddress(new byte[] {127, 0, 0, 1});
    try (var server = new ServerSocket(0, 1, loopback)) {
      server.setSoTimeout(5000);
      var executor = Executors.newSingleThreadExecutor();
      try {
        var received = executor.submit(() -> readNameHeader(server));
        var connection =
            EcourierClientOptions.builder()
                .baseUrl("http://127.0.0.1:" + server.getLocalPort())
                .requestTimeout(java.time.Duration.ofSeconds(5))
                .build();
        new EcourierClient("local", connection)
            .request(
                "GET", "/check", RequestOptions.builder().headers(Map.of("X-Name", value)).build());
        assertEquals("X-Name: " + value, received.get(5, TimeUnit.SECONDS));
      } finally {
        executor.shutdownNow();
      }
    }
  }

  private static String readNameHeader(ServerSocket server) throws IOException {
    try (var peer = server.accept()) {
      peer.setSoTimeout(5000);
      var reader =
          new BufferedReader(
              new InputStreamReader(peer.getInputStream(), StandardCharsets.ISO_8859_1));
      String header = null;
      String line;
      while ((line = reader.readLine()) != null && !line.isEmpty()) {
        if (line.startsWith("X-Name:")) {
          header = line;
        }
      }
      peer.getOutputStream()
          .write(
              "HTTP/1.1 204 No Content\r\nConnection: close\r\n\r\n"
                  .getBytes(StandardCharsets.US_ASCII));
      return header;
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"path parameter", "query name", "query value", "path"})
  void rejectsMalformedUrlTextBeforeSending(String argument) throws Exception {
    var calls = new AtomicInteger();
    try (var api = countingServer(calls)) {
      var client = api.client();
      for (String text : List.of("private-\uD800", "private-\uDC00")) {
        var error =
            assertThrows(
                IllegalArgumentException.class,
                () -> {
                  switch (argument) {
                    case "path parameter" -> client.companies().get(text);
                    case "query name" -> query(client, text, "value");
                    case "query value" -> query(client, "name", text);
                    case "path" -> client.request("GET", "/" + text);
                    default -> throw new AssertionError(argument);
                  }
                });
        assertEquals(argument + " must contain well-formed Unicode", error.getMessage());
      }
      assertEquals(0, calls.get());
    }
  }

  @Test
  void rejectsMalformedUnicodeInTheBaseUrl() {
    var options =
        EcourierClientOptions.builder().baseUrl("http://127.0.0.1/private-\uD800").build();
    var error =
        assertThrows(IllegalArgumentException.class, () -> new EcourierClient("local", options));
    assertEquals("baseUrl must contain well-formed Unicode", error.getMessage());
  }

  @Test
  void encodesSupplementaryCharactersInIdentifiersAndQueryParameters() throws Exception {
    try (var api =
        new LocalApi(
            exchange -> LocalApi.reply(exchange, 200, exchange.getRequestURI().toASCIIString()))) {
      var client = api.client();
      String text = "A📦 B+";
      var company = client.companies().get(text);
      assertEquals(
          "/v1/companies/A%F0%9F%93%A6%20B%2B",
          new String(company.body(), StandardCharsets.US_ASCII));
      var search = query(client, text, text);
      assertEquals(
          "/v1/search?A%F0%9F%93%A6+B%2B=A%F0%9F%93%A6+B%2B",
          new String(search.body(), StandardCharsets.US_ASCII));
    }
  }

  private static HttpResponse<byte[]> query(EcourierClient client, String name, String value) {
    var options = RequestOptions.builder().query(Map.of(name, List.of(value))).build();
    return client.request("GET", "/search", options);
  }

  private static LocalApi countingServer(AtomicInteger calls) throws IOException {
    return new LocalApi(
        exchange -> {
          calls.incrementAndGet();
          LocalApi.reply(exchange, 200, "{}");
        });
  }
}
