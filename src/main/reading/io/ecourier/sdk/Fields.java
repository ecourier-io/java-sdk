package io.ecourier.sdk;

import java.net.http.HttpResponse;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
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
  private final String place;
  // The HTTP response being read. A webhook body has none.
  private final HttpResponse<byte[]> response;

  private Fields(Object value, String type, String place, HttpResponse<byte[]> response) {
    if (!(value instanceof Map<?, ?> map)) {
      throw new IllegalArgumentException("Expected object for " + type);
    }
    this.object = map;
    this.type = type;
    this.place = place;
    this.response = response;
  }

  static <T> T response(HttpResponse<byte[]> response, Class<T> type, Function<Fields, T> read) {
    return read.apply(body(response, type.getSimpleName()));
  }

  static <T> Page<T> pageResponse(
      HttpResponse<byte[]> response,
      Class<T> item,
      Function<Fields, T> read,
      Page.Metadata metadata) {
    return body(response, "Page").page(item, read, metadata);
  }

  private static Fields body(HttpResponse<byte[]> response, String type) {
    try {
      return new Fields(JsonReader.parse(response.body()), type, "", response);
    } catch (IllegalArgumentException ex) {
      throw new UnexpectedResponseException("Could not read " + type, response, ex);
    }
  }

  private static final class InvalidField extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    InvalidField(String name, Throwable cause) {
      super("Invalid field " + name, cause);
    }
  }

  static Fields event(Object value, String type) {
    return new Fields(value, type, "", null);
  }

  <T> T required(String name, Function<Object, T> parse) {
    Object value = object.get(name);
    if (value == null) {
      if (response == null) {
        return null;
      }
      throw new MissingResponseFieldException(type, place + name, response);
    }
    return convert(name, value, parse);
  }

  private <T> T convert(String name, Object value, Function<Object, T> parse) {
    try {
      return parse.apply(value);
    } catch (InvalidField nested) {
      throw nested;
    } catch (IllegalArgumentException | DateTimeException ex) {
      if (response == null) {
        throw new InvalidField(name, ex);
      }
      throw new InvalidResponseFieldException(type, place + name, response, ex);
    }
  }

  <T> Optional<T> optional(String name, Function<Object, T> parse) {
    return Optional.ofNullable(object.get(name)).map(value -> convert(name, value, parse));
  }

  <T> List<T> list(String name, Function<Object, T> parse) {
    if (response == null && object.get(name) == null) {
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
    return value -> read.apply(new Fields(value, model.getSimpleName(), "", response));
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

  private <T> Page<T> page(Class<T> item, Function<Fields, T> read, Page.Metadata metadata) {
    var items = list("data", model(item, read));
    var meta = required("meta", value -> new Fields(value, "Page", "meta.", response));
    int last = meta.required("last_page", Fields::integer);
    if (metadata == Page.Metadata.LAST_PAGE_ONLY) {
      return new Page<>(items, 0, last, 0, 0);
    }
    return new Page<>(
        items,
        meta.required("current_page", Fields::integer),
        last,
        meta.required("per_page", Fields::integer),
        meta.required("total", Fields::integer));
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
    LocalDateTime local;
    try {
      local = LocalDateTime.parse(match.group(1));
    } catch (DateTimeParseException ex) {
      // The JDK message quotes the timestamp. Keep the error type and position without the text.
      throw new DateTimeParseException("Timestamp is not in the calendar", "", ex.getErrorIndex());
    }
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
