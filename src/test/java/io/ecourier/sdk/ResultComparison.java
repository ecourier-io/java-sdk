package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class ResultComparison {
  private ResultComparison() {}

  static void compare(String path, JsonNode expected, Object actual) {
    if (actual instanceof Optional<?> optional) {
      compare(path, expected, optional.orElse(null));
      return;
    }
    if (expected.isNull()) {
      if (actual != null && !(actual instanceof JsonNode node && node.isNull())) {
        throw FixtureData.failure(path);
      }
      return;
    }
    if (actual == null) {
      throw FixtureData.failure(path);
    }
    if (expected.isObject()) {
      object(path, expected, actual);
      return;
    }
    if (expected.isArray()) {
      array(path, expected, actual);
      return;
    }
    scalar(path, expected, actual);
  }

  private static void object(String path, JsonNode expected, Object actual) {
    if (actual instanceof JsonNode node && !node.isObject()) {
      throw FixtureData.failure(path);
    }
    if (!(actual instanceof Map<?, ?>
        || actual instanceof JsonNode
        || actual.getClass().getPackageName().equals("io.ecourier.sdk"))) {
      throw FixtureData.failure(path);
    }
    expected
        .properties()
        .forEach(
            entry ->
                compare(
                    path + "." + entry.getKey(), entry.getValue(), member(actual, entry.getKey())));
  }

  private static void array(String path, JsonNode expected, Object actual) {
    if (actual instanceof List<?> items) {
      if (expected.size() != items.size()) {
        throw FixtureData.failure(path);
      }
      for (int index = 0; index < items.size(); index++) {
        compare(path + "[" + index + "]", expected.get(index), items.get(index));
      }
      return;
    }
    if (actual instanceof JsonNode json && json.isArray() && json.size() == expected.size()) {
      for (int index = 0; index < json.size(); index++) {
        compare(path + "[" + index + "]", expected.get(index), json.get(index));
      }
      return;
    }
    throw FixtureData.failure(path);
  }

  private static void scalar(String path, JsonNode expected, Object actual) {
    JsonNode json = scalarValue(actual);
    if (sameNumber(expected, json)) {
      return;
    }
    if (expected.isTextual()
        && json.isTextual()
        && sameInstant(expected.textValue(), json.textValue())) {
      return;
    }
    if (!expected.equals(json)) {
      throw FixtureData.failure(path);
    }
  }

  private static JsonNode scalarValue(Object actual) {
    Object value = actual instanceof Instant ? actual.toString() : actual;
    if (!(value instanceof String
        || value instanceof Boolean
        || value instanceof Number
        || value instanceof JsonNode)) {
      value = invoke(value, "value");
    }
    return FixtureData.JSON.valueToTree(value);
  }

  private static boolean sameNumber(JsonNode first, JsonNode second) {
    return first.isNumber()
        && second.isNumber()
        && first.decimalValue().compareTo(second.decimalValue()) == 0;
  }

  private static final java.util.regex.Pattern TIME =
      java.util.regex.Pattern.compile(
          "((?!0000)[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(?:\\.[0-9]{1,9})?)"
              + "(Z|[+-](?:[01][0-9]|2[0-3]):[0-5][0-9])");

  private static boolean sameInstant(String a, String b) {
    try {
      Instant first = instant(a);
      Instant second = instant(b);
      return first != null && second != null && first.toEpochMilli() == second.toEpochMilli();
    } catch (DateTimeParseException ex) {
      return false;
    }
  }

  private static Instant instant(String text) {
    var match = TIME.matcher(text);
    if (!match.matches()) {
      return null;
    }
    Instant local =
        java.time.LocalDateTime.parse(match.group(1)).toInstant(java.time.ZoneOffset.UTC);
    String offset = match.group(2);
    if (offset.equals("Z")) {
      return local;
    }
    int minutes =
        Integer.parseInt(offset.substring(1, 3)) * 60 + Integer.parseInt(offset.substring(4));
    return local.minusSeconds((offset.charAt(0) == '-' ? -1 : 1) * 60L * minutes);
  }

  static Object member(Object actual, String name) {
    if (actual instanceof JsonNode json) {
      return json.get(name);
    }
    if (actual instanceof Map<?, ?> map) {
      return map.get(name);
    }
    return invoke(actual, "get" + pascal(name));
  }

  static String pascal(String name) {
    var buffer = new StringBuilder();
    boolean upper = true;
    for (int index = 0; index < name.length(); index++) {
      char character = name.charAt(index);
      if (character == '_') {
        upper = true;
      } else {
        buffer.append(upper ? Character.toUpperCase(character) : character);
        upper = false;
      }
    }
    return buffer.toString();
  }

  private static Object invoke(Object target, String method) {
    try {
      return target.getClass().getMethod(method).invoke(target);
    } catch (NoSuchMethodException absent) {
      return null;
    } catch (IllegalAccessException | InvocationTargetException ex) {
      throw new LinkageError(ex.getMessage(), ex);
    }
  }
}
