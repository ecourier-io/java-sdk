package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

final class RequestCall {
  private RequestCall() {}

  static Object run(EcourierClient client, Path root, JsonNode request) throws IOException {
    FixtureData.keys(request, "request", "method", "path", "query", "headers", "json", "body");
    var builder = RequestOptions.builder();
    var headers = new LinkedHashMap<String, String>();
    request
        .path("headers")
        .properties()
        .forEach(entry -> headers.put(entry.getKey(), entry.getValue().asText()));
    builder.headers(headers);
    var query = new LinkedHashMap<String, List<String>>();
    request
        .path("query")
        .properties()
        .forEach(
            entry -> {
              var values = new ArrayList<String>();
              if (entry.getValue().isArray()) {
                entry.getValue().forEach(node -> values.add(node.asText()));
              } else {
                values.add(entry.getValue().asText());
              }
              query.put(entry.getKey(), values);
            });
    builder.query(query);
    if (request.has("json")) {
      builder.json(FixtureData.JSON.treeToValue(request.get("json"), Object.class));
    }
    if (request.has("body")) {
      builder.body(FixtureData.file(root, request.get("body")));
    }
    return client.request(
        request.required("method").asText(), request.required("path").asText(), builder.build());
  }
}
