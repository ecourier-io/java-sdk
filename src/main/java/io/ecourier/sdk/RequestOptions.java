package io.ecourier.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Query parameters, headers and body for an additional API request. */
public final class RequestOptions {
  final Map<String, List<String>> query;
  final Map<String, String> headers;
  final byte[] json;
  final byte[] body;

  private RequestOptions(Builder builder) {
    query = builder.query;
    headers = builder.headers;
    json = builder.json;
    body = builder.body;
  }

  /** {@return an empty options builder} */
  public static Builder builder() {
    return new Builder();
  }

  static RequestOptions forPage(Map<String, List<String>> filters, int number) {
    var query = new LinkedHashMap<>(filters);
    query.putIfAbsent("per_page", List.of("25"));
    query.put("page", List.of(Integer.toString(number)));
    return builder().query(query).build();
  }

  static RequestOptions forModel(String argument, Map<String, Object> body) {
    return forModel(argument, body, Map.of());
  }

  static RequestOptions forModel(
      String argument, Map<String, Object> body, Map<String, String> headers) {
    var builder = builder().headers(headers);
    builder.json = JsonWriter.model(argument, body);
    return builder.build();
  }

  /** Configures a request under the client's base URL. */
  public static final class Builder {
    private Map<String, List<String>> query = Map.of();
    private Map<String, String> headers = Map.of();
    private byte[] json;
    private byte[] body;

    private Builder() {}

    /**
     * Sets repeated query parameters to append to the path.
     *
     * @param query query names and their ordered values
     * @return this builder
     */
    public Builder query(Map<String, List<String>> query) {
      var copy = new LinkedHashMap<String, List<String>>();
      query.forEach((name, values) -> copy.put(name, List.copyOf(values)));
      this.query = java.util.Collections.unmodifiableMap(copy);
      return this;
    }

    /**
     * Sets additional headers. Use printable ASCII for values. Horizontal tabs are also supported
     * inside a value. Leading and trailing whitespace is rejected when sending the request.
     * Authentication and client identity are supplied by the client.
     *
     * @param headers header names and values
     * @return this builder
     */
    public Builder headers(Map<String, String> headers) {
      this.headers = Map.copyOf(headers);
      return this;
    }

    /**
     * Sets a JSON body. String values and object keys must contain well-formed Unicode. A null
     * value sends JSON null.
     *
     * @param json a JSON scalar, list or string-keyed map
     * @return this builder
     * @throws IllegalArgumentException if the value contains a cycle or cannot be encoded as JSON
     */
    public Builder json(Object json) {
      // Capture the bytes now so later changes to the caller's collections cannot affect a request.
      this.json = JsonWriter.bytes(json);
      return this;
    }

    /**
     * Sets the exact bytes to send.
     *
     * @param body request body
     * @return this builder
     */
    public Builder body(byte[] body) {
      this.body = body.clone();
      return this;
    }

    /** {@return immutable request options} */
    public RequestOptions build() {
      return new RequestOptions(this);
    }
  }
}
