package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.AbstractSequentialList;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ClientContractTest {
  @Test
  void rejectsOutOfRangePortAtConstruction() {
    var options = EcourierClientOptions.builder().baseUrl("http://127.0.0.1:65536/v1").build();
    var error =
        assertThrows(IllegalArgumentException.class, () -> new EcourierClient("key", options));
    assertEquals("baseUrl port must be in the range 0 to 65535", error.getMessage());
  }

  @Test
  void sendsMatchingContentTypeOverridesOnce() throws Exception {
    String mediaType = "application/vnd.example+json";
    var seen = new java.util.concurrent.atomic.AtomicReference<List<String>>();
    try (var api =
        new LocalApi(
            exchange -> {
              seen.set(List.copyOf(exchange.getRequestHeaders().get("Content-Type")));
              LocalApi.reply(exchange, 200, "{}");
            })) {
      var options =
          RequestOptions.builder()
              .json(Map.of())
              .headers(Map.of("Content-Type", mediaType, "content-type", mediaType))
              .build();
      api.client().request("POST", "/check", options);
      assertEquals(List.of(mediaType), seen.get());
    }
  }

  @Test
  void rejectsConflictingContentTypesBeforeSending() throws Exception {
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 200, "{}");
            })) {
      var client = api.client();
      var options =
          RequestOptions.builder()
              .json(null)
              .headers(Map.of("Content-Type", "application/json", "CONTENT-TYPE", "text/plain"))
              .build();
      var error =
          assertThrows(
              IllegalArgumentException.class, () -> client.request("POST", "/check", options));
      assertEquals("Supply only one Content-Type value", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @Test
  void defaultBaseUrl() {
    assertEquals("https://api.ecourier.io/v1", EcourierClientOptions.builder().build().baseUrl);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "localhost",
        "service.localhost",
        "127.0.0.1",
        "127.44.12.2",
        "127.255.255.255",
        "[::1]"
      })
  void acceptsLoopback(String host) {
    new EcourierClient("key", EcourierClientOptions.builder().baseUrl("http://" + host).build());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "localhost.example.org",
        "127.0.0.1.example.org",
        "127.0.0.0",
        "10.0.0.1",
        "[::2]",
        "api.example.org"
      })
  void refusesInsecureRemoteHost(String host) {
    var options = EcourierClientOptions.builder().baseUrl("http://" + host).build();
    assertThrows(IllegalArgumentException.class, () -> new EcourierClient("key", options));
  }

  @Test
  void timeoutDefaultsAndOverrides() {
    var defaults = EcourierClientOptions.builder().build();
    assertEquals(Duration.ofSeconds(10), defaults.connectTimeout);
    assertEquals(Duration.ofSeconds(100), defaults.requestTimeout);
    var custom =
        EcourierClientOptions.builder()
            .requestTimeout(Duration.ofMillis(500))
            .connectTimeout(Duration.ofSeconds(2))
            .build();
    assertEquals(Duration.ofMillis(500), custom.requestTimeout);
    assertEquals(Duration.ofSeconds(2), custom.connectTimeout);
  }

  @ParameterizedTest
  @NullAndEmptySource
  void refusesEmptyKey(String key) {
    assertThrows(IllegalArgumentException.class, () -> new EcourierClient(key));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "private-é",
        "private-\u2603",
        "private-\r",
        "private-\n",
        "private-\0",
        "private- "
      })
  void refusesUnusableAuthorizationAtConstruction(String key) {
    var error = assertThrows(IllegalArgumentException.class, () -> new EcourierClient(key));
    assertEquals(
        "apiKey has a character that cannot be sent in an HTTP header", error.getMessage());
    assertNull(error.getCause());
  }

  @ParameterizedTest
  @ValueSource(longs = {0, -1})
  void refusesInvalidConnectTimeout(long seconds) {
    assertThrows(
        IllegalArgumentException.class,
        () -> EcourierClientOptions.builder().connectTimeout(Duration.ofSeconds(seconds)).build());
  }

  @ParameterizedTest
  @ValueSource(longs = {0, -1})
  void refusesInvalidRequestTimeout(long seconds) {
    assertThrows(
        IllegalArgumentException.class,
        () -> EcourierClientOptions.builder().requestTimeout(Duration.ofSeconds(seconds)).build());
  }

  @Test
  void identifiesLibraryRuntimeAndOperatingSystem() throws Exception {
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(
                    exchange, 200, exchange.getRequestHeaders().getFirst("User-Agent")))) {
      String actual =
          new String(api.client().request("GET", "/agent").body(), StandardCharsets.UTF_8);
      assertEquals(
          "ecourier-java-sdk/"
              + SdkVersion.VALUE
              + " (Java "
              + Runtime.version()
              + "; "
              + Transport.osFamily(System.getProperty("os.name"))
              + ") java-http-client",
          actual);
    }
  }

  // Exercise other hosts without changing the JVM-wide os.name used by the HTTP client.
  @ParameterizedTest
  @CsvSource({
    "Linux, Linux",
    "Windows 11, Windows",
    "Mac OS X, Darwin",
    "Darwin, Darwin",
    "FreeBSD, BSD",
    "OpenBSD, BSD",
    "SunOS, Solaris",
    "Solaris, Solaris",
    "AIX, Unknown"
  })
  void mapsOperatingSystemNameToUserAgentFamily(String osName, String expectedFamily) {
    assertEquals(expectedFamily, Transport.osFamily(osName));
  }

  @Test
  void parallelCallsKeepTheirOwnResponses() throws Exception {
    try (var api =
        new LocalApi(
            exchange -> LocalApi.reply(exchange, 200, exchange.getRequestURI().getPath()))) {
      var client = api.client();
      IntStream.range(0, 12)
          .parallel()
          .forEach(
              index -> {
                String path = "/item/" + index;
                assertEquals(
                    "/v1" + path,
                    new String(client.request("GET", path).body(), StandardCharsets.UTF_8));
              });
    }
  }

  @Test
  void reusesConnections() throws Exception {
    Set<Integer> ports = ConcurrentHashMap.newKeySet();
    try (var api =
        new LocalApi(
            exchange -> {
              ports.add(exchange.getRemoteAddress().getPort());
              LocalApi.reply(exchange, 200, "ok");
            })) {
      var client = api.client();
      for (int index = 0; index < 5; index++) {
        assertEquals(200, client.request("GET", "/ping").statusCode());
      }
      assertTrue(ports.size() < 5);
    }
  }

  @Test
  void ignoresCallerHost() throws Exception {
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(exchange, 200, exchange.getRequestHeaders().getFirst("Host")))) {
      var options = RequestOptions.builder().headers(Map.of("hOSt", "example.org")).build();
      String actual =
          new String(api.client().request("GET", "/ping", options).body(), StandardCharsets.UTF_8);
      assertEquals(java.net.URI.create(api.url()).getAuthority(), actual);
    }
  }

  @Test
  void stringFormsHideCredentials() {
    String secret = "credential-for-print-test";
    for (Object value :
        List.of(
            new EcourierClient(secret),
            RequestOptions.builder().headers(Map.of("X-Secret", secret)).build())) {
      assertFalse(value.toString().contains(secret));
    }
  }

  @Test
  void rejectsNullBeforeCallingServer() throws Exception {
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 200, "{}");
            })) {
      var client = api.client();
      assertThrows(NullPointerException.class, () -> client.companies().find(null));
      assertThrows(NullPointerException.class, () -> client.participants().create(null));
      assertEquals(0, calls.get());
    }
  }

  @Test
  void rejectsNonJsonBeforeSending() throws Exception {
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 200, "{}");
            })) {
      var client = api.client();
      assertThrows(
          IllegalArgumentException.class,
          () ->
              client.request(
                  "POST", "/extra", RequestOptions.builder().json(new Object()).build()));
      assertEquals(0, calls.get());
    }
  }

  @Test
  void reportsNestedInvalidJsonPath() {
    String secret = "private-value";
    Object value =
        new Object() {
          @Override
          public String toString() {
            return secret;
          }
        };
    var error =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                RequestOptions.builder().json(Map.of("lines", List.of(Map.of("quantity", value)))));
    assertTrue(error.getMessage().contains("json.lines[0].quantity"));
    assertFalse(error.getMessage().contains(secret));
  }

  @Test
  void rejectsMalformedTopLevelJsonString() {
    var error =
        assertThrows(
            IllegalArgumentException.class, () -> RequestOptions.builder().json("private\uD800"));
    assertEquals("json must contain well-formed Unicode", error.getMessage());
  }

  @Test
  void identifiesMalformedNestedJsonString() {
    var payload = Map.of("lines", List.of(Map.of("item_description", "private\uDC00")));
    var error =
        assertThrows(IllegalArgumentException.class, () -> RequestOptions.builder().json(payload));
    assertEquals(
        "json.lines[0].item_description must contain well-formed Unicode", error.getMessage());
  }

  @Test
  void identifiesContainingObjectForMalformedJsonKey() {
    var payload = Map.of("lines", List.of(Map.of("private\uD800", 1)));
    var error =
        assertThrows(IllegalArgumentException.class, () -> RequestOptions.builder().json(payload));
    assertEquals(
        "Object key at json.lines[0] must contain well-formed Unicode", error.getMessage());
  }

  @Test
  void sendsValidUnicodeInJsonKeysAndValues() throws Exception {
    String text = "A\uD842\uDFB7\uFFFD";
    var options = RequestOptions.builder().json(Map.of(text, text)).build();
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(
                    exchange,
                    200,
                    new String(
                        exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)))) {
      var reply = api.client().request("POST", "/echo", options);
      assertEquals(text, FixtureData.JSON.readTree(reply.body()).required(text).textValue());
    }
  }

  @Test
  void sendsDeepJsonWithoutRecursingOrDroppingLevels() throws Exception {
    int depth = 1024;
    Object nested = null;
    for (int i = 0; i < depth; i++) {
      nested = Map.of("items", java.util.Collections.singletonList(nested));
    }
    var options = RequestOptions.builder().json(nested).build();
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(
                    exchange,
                    200,
                    new String(
                        exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)))) {
      var reply = api.client().request("POST", "/echo", options);
      assertEquals(
          "{\"items\":[".repeat(depth) + "null" + "]}".repeat(depth),
          new String(reply.body(), StandardCharsets.UTF_8));
    }
  }

  @Test
  void rejectsCircularJsonAtTheOffendingPath() {
    var list = new ArrayList<Object>();
    list.add(Map.of("parent", list));
    var error =
        assertThrows(IllegalArgumentException.class, () -> RequestOptions.builder().json(list));
    assertEquals("Cyclic JSON value at json[0].parent", error.getMessage());
  }

  @Test
  void writesSharedJsonObjectsAtEachOccurrence() throws Exception {
    var shared = Map.of("value", "same");
    var options = RequestOptions.builder().json(List.of(shared, shared)).build();
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(
                    exchange,
                    200,
                    new String(
                        exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)))) {
      var reply = api.client().request("POST", "/echo", options);
      assertEquals(
          "[{\"value\":\"same\"},{\"value\":\"same\"}]",
          new String(reply.body(), StandardCharsets.UTF_8));
    }
  }

  @Test
  void capturesSequentialJsonInputWhenItIsSet() throws Exception {
    var backing = new ArrayList<>(List.of("first", "second"));
    var values =
        new AbstractSequentialList<String>() {
          @Override
          public int size() {
            return backing.size();
          }

          @Override
          public ListIterator<String> listIterator(int index) {
            return backing.listIterator(index);
          }

          @Override
          public String get(int index) {
            throw new AssertionError("Indexed lookup on a sequential list");
          }
        };
    var builder = RequestOptions.builder().json(Map.of("values", values));
    backing.clear();
    try (var api =
        new LocalApi(
            exchange ->
                LocalApi.reply(
                    exchange,
                    200,
                    new String(
                        exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)))) {
      var response = api.client().request("POST", "/echo", builder.build());
      assertEquals(
          "{\"values\":[\"first\",\"second\"]}",
          new String(response.body(), StandardCharsets.UTF_8));
    }
  }

  @Test
  void reportsPathForNonfiniteNumber() {
    var error =
        assertThrows(
            IllegalArgumentException.class,
            () -> RequestOptions.builder().json(Map.of("numbers", List.of(Double.NaN))));
    assertTrue(error.getMessage().contains("json.numbers[0]"));
    assertFalse(error.getMessage().contains("NaN"));
  }

  @Test
  void argumentErrorsHideValues() {
    String privateValue = "sentinel-private";
    var base =
        EcourierClientOptions.builder().baseUrl("http://" + privateValue + ".example").build();
    assertFalse(
        assertThrows(IllegalArgumentException.class, () -> new EcourierClient(privateValue, base))
            .getMessage()
            .contains(privateValue));
    var client =
        new EcourierClient(
            "local", EcourierClientOptions.builder().baseUrl("http://127.0.0.1").build());
    assertFalse(
        assertThrows(
                IllegalArgumentException.class, () -> client.request("GET", "/../" + privateValue))
            .getMessage()
            .contains(privateValue));
  }

  @Test
  void insecureBaseUrlErrorAsksForHttps() {
    var options = EcourierClientOptions.builder().baseUrl("http://api.example.org/v1").build();
    var error =
        assertThrows(IllegalArgumentException.class, () -> new EcourierClient("key", options));
    assertTrue(error.getMessage().contains("https"));
  }

  @Test
  void refusedHeaderErrorNamesTheHeader() {
    var client =
        new EcourierClient(
            "local", EcourierClientOptions.builder().baseUrl("http://127.0.0.1").build());
    String value = "private\nvalue";
    var options = RequestOptions.builder().headers(Map.of("X-Customer", value)).build();
    var error =
        assertThrows(IllegalArgumentException.class, () -> client.request("GET", "/x", options));
    assertTrue(error.getMessage().contains("X-Customer"));
    assertFalse(error.getMessage().contains("private"));
  }

  @Test
  void invalidIdempotencyKeyIsRejectedWithoutExposingIt() {
    var client =
        new EcourierClient(
            "local", EcourierClientOptions.builder().baseUrl("http://127.0.0.1").build());
    var options = DocumentsSendXmlOptions.builder().idempotencyKey("private\nkey").build();
    var error =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client
                    .documents()
                    .sendXml(
                        new byte[0],
                        Channel.PEPPOL,
                        IdentifierScheme.GLN,
                        "1",
                        IdentifierScheme.GLN,
                        "2",
                        options));
    assertTrue(error.getMessage().contains("Idempotency-Key"));
    assertFalse(error.getMessage().contains("private"));
  }

  @Test
  void invalidHeaderIsAnArgumentError() {
    var client =
        new EcourierClient(
            "local", EcourierClientOptions.builder().baseUrl("http://127.0.0.1").build());
    String value = "private-\u2603";
    var options = RequestOptions.builder().headers(Map.of("X-Customer", value)).build();
    assertFalse(
        assertThrows(IllegalArgumentException.class, () -> client.request("GET", "/x", options))
            .getMessage()
            .contains(value));
  }
}
