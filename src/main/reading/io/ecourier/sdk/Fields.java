package io.ecourier.sdk;

import java.net.http.HttpResponse;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;

final class Fields {
  private static final Pattern TIME =
      Pattern.compile(
          "([0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(?:\\.[0-9]{1,9})?)"
              + "(Z|[+-](?:[01][0-9]|2[0-3]):[0-5][0-9])");
  private final Map<?, ?> object;
  private final String type;
  private final boolean webhook;

  private Fields(Object value, String type, boolean webhook) {
    if (!(value instanceof Map<?, ?> map)) {
      throw new IllegalArgumentException("Expected object for " + type);
    }
    this.object = map;
    this.type = type;
    this.webhook = webhook;
  }

  static <T> T response(HttpResponse<byte[]> response, Class<T> type, Function<Fields, T> read) {
    try {
      return read.apply(new Fields(JsonReader.parse(response.body()), type.getSimpleName(), false));
    } catch (IllegalArgumentException ex) {
      throw new InvalidResponseException(description(type.getSimpleName(), ex), response, ex);
    }
  }

  private static String description(String model, IllegalArgumentException error) {
    return error instanceof InvalidField
        ? "Could not read " + model + ": " + error.getMessage()
        : "Could not read " + model;
  }

  private static final class InvalidField extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    InvalidField(String name, Throwable cause) {
      super("Invalid field " + name, cause);
    }
  }

  static Fields event(Object value, String type) {
    return new Fields(value, type, true);
  }

  <T> T required(String name, Function<Object, T> parse) {
    Object value = object.get(name);
    if (value == null) {
      if (webhook) {
        return null;
      }
      throw new MissingResponseFieldException(type, name);
    }
    return convert(name, value, parse);
  }

  private static <T> T convert(String name, Object value, Function<Object, T> parse) {
    try {
      return parse.apply(value);
    } catch (IllegalArgumentException | DateTimeException ex) {
      if (ex instanceof InvalidField field) {
        throw field;
      }
      throw new InvalidField(name, ex);
    }
  }

  <T> Optional<T> optional(String name, Function<Object, T> parse) {
    return Optional.ofNullable(object.get(name)).map(value -> convert(name, value, parse));
  }

  <T> List<T> list(String name, Function<Object, T> parse) {
    if (webhook && object.get(name) == null) {
      return List.of();
    }
    return required(name, value -> array(value, parse));
  }

  static <T> List<T> array(Object value, Function<Object, T> parse) {
    if (value instanceof List<?> list) {
      return list.stream().map(parse).toList();
    }
    throw new IllegalArgumentException("Expected array");
  }

  <T> Function<Object, T> model(Class<T> model, Function<Fields, T> read) {
    return value -> read.apply(new Fields(value, model.getSimpleName(), webhook));
  }

  static Integer integer(Object value) {
    if (value instanceof java.math.BigDecimal number) {
      try {
        return number.intValueExact();
      } catch (ArithmeticException ex) {
        throw new IllegalArgumentException("Integer out of range", ex);
      }
    }
    throw new IllegalArgumentException("Expected integer");
  }

  <T> Page<T> page(Class<T> item, Function<Fields, T> read, Page.Metadata metadata) {
    var items = list("data", model(item, read));
    var meta = required("meta", value -> new Fields(value, "Page", false));
    int last = meta.meta("last_page");
    if (metadata == Page.Metadata.LAST_PAGE_ONLY) {
      return new Page<>(items, 0, last, 0, 0);
    }
    return new Page<>(
        items, meta.meta("current_page"), last, meta.meta("per_page"), meta.meta("total"));
  }

  private int meta(String field) {
    if (object.get(field) == null) {
      throw new MissingResponseFieldException("Page", "meta." + field);
    }
    return required(field, Fields::integer);
  }

  static <T> Page<T> pageResponse(
      HttpResponse<byte[]> response,
      Class<T> item,
      Function<Fields, T> read,
      Page.Metadata metadata) {
    try {
      return new Fields(JsonReader.parse(response.body()), "Page", false)
          .page(item, read, metadata);
    } catch (IllegalArgumentException ex) {
      throw new InvalidResponseException(description("Page", ex), response, ex);
    }
  }

  static String string(Object value) {
    if (value instanceof String text) {
      return text;
    }
    throw new IllegalArgumentException("Expected string");
  }

  static Boolean bool(Object value) {
    if (value instanceof Boolean flag) {
      return flag;
    }
    throw new IllegalArgumentException("Expected boolean");
  }

  static Instant instant(Object value) {
    var match = TIME.matcher(string(value));
    if (!match.matches() || match.group(1).startsWith("0000")) {
      throw new IllegalArgumentException("Invalid timestamp");
    }
    var local = LocalDateTime.parse(match.group(1));
    String offset = match.group(2);
    if (offset.equals("Z")) {
      return local.toInstant(ZoneOffset.UTC);
    }
    // The wire format allows offsets larger than Java's ZoneOffset.
    long seconds =
        Integer.parseInt(offset.substring(1, 3)) * 3600L
            + Integer.parseInt(offset.substring(4, 6)) * 60L;
    return local
        .toInstant(ZoneOffset.UTC)
        .minusSeconds(offset.charAt(0) == '-' ? -seconds : seconds);
  }
}
