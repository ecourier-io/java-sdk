package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.regex.Pattern;

final class FormComparison {
  private static final Pattern NAME = Pattern.compile(";\\s*name=\"([^\"]+)\"");
  private static final Pattern FILE = Pattern.compile(";\\s*filename=\"([^\"]+)\"");

  private FormComparison() {}

  static boolean matches(Path root, JsonNode expected, String contentType, byte[] body)
      throws IOException {
    if (contentType == null || !contentType.startsWith("multipart/form-data;")) {
      return false;
    }
    var boundary = Pattern.compile("boundary=\"?([^\";]+)\"?").matcher(contentType);
    if (!boundary.find()) {
      return false;
    }
    String delimiter = "--" + boundary.group(1);
    String text = new String(body, StandardCharsets.ISO_8859_1);
    String[] parts = text.split(Pattern.quote(delimiter), -1);
    if (parts.length < 2 || !parts[0].isEmpty() || !parts[parts.length - 1].strip().equals("--")) {
      return false;
    }
    return fields(root, expected, parts);
  }

  private static boolean fields(Path root, JsonNode expected, String[] parts) throws IOException {
    var seen = new HashSet<String>();
    for (int index = 1; index < parts.length - 1; index++) {
      String part = parts[index];
      int end = part.indexOf("\r\n\r\n");
      if (end < 0 || !part.endsWith("\r\n")) {
        return false;
      }
      String headers = part.substring(0, end);
      var name = NAME.matcher(headers);
      if (!name.find() || !seen.add(name.group(1))) {
        return false;
      }
      byte[] value =
          part.substring(end + 4, part.length() - 2).getBytes(StandardCharsets.ISO_8859_1);
      if (!part(root, expected.get(name.group(1)), headers, value)) {
        return false;
      }
    }
    return seen.size() == expected.size();
  }

  private static boolean part(Path root, JsonNode expected, String headers, byte[] value)
      throws IOException {
    if (expected == null) {
      return false;
    }
    if (expected.isTextual()) {
      return expected.asText().equals(new String(value, StandardCharsets.UTF_8));
    }
    var filename = FILE.matcher(headers);
    String wanted = expected.required("filename").asText();
    return filename.find()
        && (wanted.equals("*") || wanted.equals(filename.group(1)))
        && Arrays.equals(value, FixtureData.file(root, expected));
  }
}
