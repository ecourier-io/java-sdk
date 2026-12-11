package io.ecourier.sdk;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

final class Transport {
  private static final Pattern HEADER_NAME = Pattern.compile("[!#$%&'*+.^_`|~0-9A-Za-z-]+");
  private static final Pattern NON_ASCII = Pattern.compile("[^\\p{ASCII}]+");

  private final String base;
  private final HttpClient client;
  private final String key;
  private final Duration timeout;
  private final String userAgent;

  Transport(String key, EcourierClientOptions options) {
    if (key == null || key.isEmpty()) {
      throw new IllegalArgumentException("apiKey must not be empty");
    }
    requireHeaderValue(
        "Bearer " + key, "apiKey has a character that cannot be sent in an HTTP header");
    this.key = key;
    base = base(options.baseUrl);
    timeout = options.requestTimeout;
    client =
        // Each client owns its connection pool. Bound connection setup and refuse redirects.
        HttpClient.newBuilder()
            .connectTimeout(options.connectTimeout)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    userAgent =
        "ecourier-java-sdk/"
            + SdkVersion.VALUE
            + " (Java "
            + Runtime.version()
            + "; "
            + osFamily(System.getProperty("os.name"))
            + ") java-http-client";
  }

  private static String base(String url) {
    URI uri = absolute(url);
    if (uri.getRawUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
      throw new IllegalArgumentException(
          "baseUrl must not have user information, a query or a fragment");
    }
    if (!"https".equalsIgnoreCase(uri.getScheme())
        && !("http".equalsIgnoreCase(uri.getScheme()) && loopback(uri.getHost()))) {
      throw new IllegalArgumentException(
          "baseUrl must use https. Plain http is accepted for a loopback host only");
    }
    return escapeNonAscii(url.replaceFirst("/+$", ""));
  }

  private static URI absolute(String url) {
    String required = "baseUrl must be an absolute URL with a host";
    if (url == null) {
      throw new IllegalArgumentException(required);
    }
    requireUnicode(url, "baseUrl");
    URI uri;
    try {
      uri = URI.create(url);
    } catch (IllegalArgumentException ex) {
      // The JDK diagnostic quotes the URL.
      throw new IllegalArgumentException(required);
    }
    if (uri.getHost() == null) {
      throw new IllegalArgumentException(required);
    }
    if (uri.getPort() > 65535) {
      throw new IllegalArgumentException("baseUrl port must be in the range 0 to 65535");
    }
    return uri;
  }

  private static boolean loopback(String host) {
    String lower = host.toLowerCase(Locale.ROOT);
    if (lower.equals("localhost") || lower.endsWith(".localhost") || lower.equals("[::1]")) {
      return true;
    }
    if (!lower.matches("127(?:\\.(?:0|[1-9][0-9]{0,2})){3}") || lower.equals("127.0.0.0")) {
      return false;
    }
    return Arrays.stream(lower.split("\\."))
        .mapToInt(Integer::parseInt)
        .allMatch(number -> number <= 255);
  }

  static String osFamily(String name) {
    String lower = name.toLowerCase(Locale.ROOT);
    if (lower.startsWith("windows")) {
      return "Windows";
    }
    if (lower.contains("linux")) {
      return "Linux";
    }
    if (lower.contains("mac") || lower.contains("darwin")) {
      return "Darwin";
    }
    if (lower.contains("bsd")) {
      return "BSD";
    }
    if (lower.contains("sunos") || lower.contains("solaris")) {
      return "Solaris";
    }
    return "Unknown";
  }

  static String segment(String value) {
    Objects.requireNonNull(value);
    if (value.isEmpty() || value.equals(".") || value.equals("..")) {
      throw new IllegalArgumentException("A path parameter must not be empty, \".\" or \"..\"");
    }
    return encode(value, "path parameter").replace("+", "%20");
  }

  HttpResponse<byte[]> get(String path) {
    return request("GET", path, RequestOptions.builder().build());
  }

  HttpResponse<byte[]> request(String method, String path, RequestOptions options) {
    var request = build(method, path, options);
    var response = send(request, HttpResponse.BodyHandlers.ofByteArray());
    if (response.statusCode() / 100 != 2) {
      throw ApiErrors.forResponse(response, key);
    }
    return response;
  }

  InputStream stream(String path, RequestOptions options) {
    HttpResponse<?> response = send(build("GET", path, options), this::downloadBody);
    if (response.body() instanceof InputStream stream) {
      return stream;
    }
    // The error subscriber produces byte[] exclusively. Keep the JDK response and its metadata.
    @SuppressWarnings("unchecked")
    var error = (HttpResponse<byte[]>) response;
    throw ApiErrors.forResponse(error, key);
  }

  private HttpResponse.BodySubscriber<Object> downloadBody(HttpResponse.ResponseInfo info) {
    HttpResponse.BodySubscriber<?> subscriber =
        info.statusCode() / 100 == 2
            ? new DownloadStream(timeout)
            : HttpResponse.BodySubscribers.ofByteArray();
    return HttpResponse.BodySubscribers.mapping(subscriber, body -> body);
  }

  private HttpRequest build(String method, String path, RequestOptions options) {
    if (options.json != null && options.body != null) {
      throw new IllegalArgumentException("A request takes json or body, and not both");
    }
    var builder = HttpRequest.newBuilder(URI.create(base + target(path, options.query)));
    builder.header("Authorization", "Bearer " + key).header("User-Agent", userAgent);
    addHeaders(builder, options);
    byte[] bytes = options.json != null ? options.json : options.body;
    var publisher =
        bytes == null
            ? HttpRequest.BodyPublishers.noBody()
            : HttpRequest.BodyPublishers.ofByteArray(bytes);
    try {
      return builder.method(method, publisher).build();
    } catch (IllegalArgumentException ex) {
      // The JDK diagnostic quotes the method.
      throw new IllegalArgumentException("method must be an HTTP method name, such as GET");
    }
  }

  private static void addHeaders(HttpRequest.Builder builder, RequestOptions options) {
    String contentType = null;
    for (var entry : options.headers.entrySet()) {
      String name = entry.getKey();
      String value = entry.getValue();
      if (!HEADER_NAME.matcher(name).matches()) {
        throw new IllegalArgumentException("Request header name must be an HTTP token");
      }
      if ("Content-Type".equalsIgnoreCase(name)) {
        if (contentType != null && !contentType.equals(value)) {
          throw new IllegalArgumentException("Supply only one Content-Type value");
        }
        contentType = value;
      } else if (!protectedHeader(name)) {
        header(builder, name, value);
      }
    }
    if (contentType != null) {
      header(builder, "Content-Type", contentType);
    } else if (options.json != null) {
      builder.header("Content-Type", "application/json");
    }
  }

  private static void header(HttpRequest.Builder builder, String name, String value) {
    String refused = "Request header " + name + " cannot be sent with that name or value";
    requireHeaderValue(value, refused);
    try {
      builder.header(name, value);
    } catch (IllegalArgumentException ex) {
      // The JDK diagnostic can quote the value.
      throw new IllegalArgumentException(refused);
    }
  }

  private static void requireHeaderValue(String value, String refused) {
    // The JDK trims surrounding whitespace and can replace non-ASCII with '?' on HTTP/1.1.
    if (!value.equals(value.trim())
        || !value.chars().allMatch(c -> c == '\t' || (c >= ' ' && c <= '~'))) {
      throw new IllegalArgumentException(refused);
    }
  }

  private static boolean protectedHeader(String name) {
    return "Host".equalsIgnoreCase(name)
        || "Authorization".equalsIgnoreCase(name)
        || "User-Agent".equalsIgnoreCase(name);
  }

  private static String target(String path, java.util.Map<String, java.util.List<String>> query) {
    Objects.requireNonNull(path);
    requireUnicode(path, "path");
    URI relative;
    try {
      relative = URI.create(path);
    } catch (IllegalArgumentException ex) {
      // The JDK diagnostic quotes the path.
      throw new IllegalArgumentException("path has a character a URL cannot hold");
    }
    if (relative.isAbsolute()
        || relative.getRawAuthority() != null
        || relative.getRawFragment() != null) {
      throw new IllegalArgumentException(
          "path must be relative to the base URL, without a host or a fragment");
    }
    String raw = escapeNonAscii(relative.getRawPath());
    checkPath(raw);
    var parts = new java.util.StringJoiner("&");
    if (relative.getRawQuery() != null) {
      parts.add(escapeNonAscii(relative.getRawQuery()));
    }
    query.forEach(
        (name, values) -> {
          String encodedName = encode(name, "query name");
          values.forEach(value -> parts.add(encodedName + "=" + encode(value, "query value")));
        });
    return (raw.startsWith("/") ? raw : "/" + raw) + (parts.length() == 0 ? "" : "?" + parts);
  }

  private static void checkPath(String path) {
    int depth = 0;
    for (String segment : path.replaceAll("(?i)%2e", ".").split("/", -1)) {
      if (segment.equals("..")) {
        if (depth == 0) {
          throw new IllegalArgumentException("path must not leave the base URL with \"..\"");
        }
        depth--;
      } else if (!segment.isEmpty() && !segment.equals(".")) {
        depth++;
      }
    }
  }

  private static String escapeNonAscii(String text) {
    // URI.toASCIIString normalizes Unicode. Encode only literal non-ASCII runs so existing
    // escapes and delimiters keep their meaning and identifiers preserve their original spelling.
    return NON_ASCII
        .matcher(text)
        .replaceAll(match -> URLEncoder.encode(match.group(), StandardCharsets.UTF_8));
  }

  private static String encode(String text, String argument) {
    requireUnicode(text, argument);
    return URLEncoder.encode(text, StandardCharsets.UTF_8);
  }

  static void requireUnicode(String text, String argument) {
    if (malformed(text)) {
      throw new IllegalArgumentException(argument + " must contain well-formed Unicode");
    }
  }

  static boolean malformed(String text) {
    // codePoints combines valid surrogate pairs. Any remaining surrogate is unpaired.
    return text.codePoints()
        .anyMatch(c -> c >= Character.MIN_SURROGATE && c <= Character.MAX_SURROGATE);
  }

  private <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
    // The JDK request timeout can expire at headers. Time the entire selected body handler.
    var pending = client.sendAsync(request, handler);
    try {
      return pending.get(TimeUnit.NANOSECONDS.convert(timeout), TimeUnit.NANOSECONDS);
    } catch (InterruptedException ex) {
      pending.cancel(true);
      Thread.currentThread().interrupt();
      throw new NetworkException("Request interrupted", ex);
    } catch (TimeoutException ex) {
      pending.cancel(true);
      throw new NetworkException("Request timeout", ex);
    } catch (ExecutionException ex) {
      Throwable cause = ex.getCause();
      String message =
          cause instanceof HttpTimeoutException
              ? "Request timeout"
              : "Network failure: " + cause.getClass().getSimpleName();
      throw new NetworkException(message, cause);
    }
  }
}
