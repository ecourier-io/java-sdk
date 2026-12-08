package io.ecourier.sdk;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

final class FixtureData {
  static final ObjectMapper JSON =
      new ObjectMapper()
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
  static final ObjectMapper YAML =
      new ObjectMapper(new YAMLFactory()).enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

  private FixtureData() {}

  static void keys(JsonNode node, String path, String... allowed) {
    Set<String> names = Set.of(allowed);
    node.fieldNames()
        .forEachRemaining(
            name -> {
              if (!names.contains(name)) {
                throw failure(path.isEmpty() ? name : path + "." + name);
              }
            });
  }

  static AssertionError failure(String path) {
    return new Mismatch(path);
  }

  static final class Mismatch extends AssertionError {
    private static final long serialVersionUID = 1L;

    Mismatch(String path) {
      super(path);
    }
  }

  static JsonNode json(String path, byte[] body) {
    try {
      var parsed = JSON.readTree(body);
      if (parsed == null || parsed.isMissingNode()) {
        throw failure(path);
      }
      return parsed;
    } catch (IOException invalid) {
      throw failure(path);
    }
  }

  static byte[] file(Path root, JsonNode descriptor) throws IOException {
    Path files = root.resolve("conformance/files").toAbsolutePath().normalize();
    Path path = files.resolve(descriptor.required("file").textValue()).normalize();
    if (!path.startsWith(files)) {
      throw new IOException("Invalid fixture file path");
    }
    return Files.readAllBytes(path);
  }
}
