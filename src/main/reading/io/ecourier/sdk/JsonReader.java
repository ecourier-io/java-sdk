package io.ecourier.sdk;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.regex.Pattern;

/** Reads UTF-8 JSON without exposing a JSON library in the SDK. */
final class JsonReader {
  private static final Pattern NUMBER =
      Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");
  private final String input;
  private int position;

  private JsonReader(String input) {
    this.input = input;
  }

  static Object parse(byte[] bytes) {
    try {
      var reader =
          new JsonReader(
              StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString());
      Object value = reader.value(0);
      reader.space();
      if (reader.position != reader.input.length()) {
        throw invalid();
      }
      return value;
    } catch (CharacterCodingException error) {
      throw new IllegalArgumentException("Invalid UTF-8", error);
    }
  }

  private static IllegalArgumentException invalid() {
    return new IllegalArgumentException("Invalid JSON");
  }

  private void space() {
    while (position < input.length() && " \t\r\n".indexOf(input.charAt(position)) >= 0) {
      position++;
    }
  }

  private boolean take(char token) {
    if (position < input.length() && input.charAt(position) == token) {
      position++;
      return true;
    }
    return false;
  }

  private void require(char token) {
    if (!take(token)) {
      throw invalid();
    }
  }

  private Object value(int depth) {
    space();
    if (depth > 128 || position == input.length()) {
      throw invalid();
    }
    return switch (input.charAt(position)) {
      case '{' -> object(depth + 1);
      case '[' -> array(depth + 1);
      case '"' -> string();
      case 'f' -> literal("false", false);
      case 't' -> literal("true", true);
      case 'n' -> literal("null", null);
      default -> number();
    };
  }

  private Object literal(String spelling, Object value) {
    if (!input.startsWith(spelling, position)) {
      throw invalid();
    }
    position += spelling.length();
    return value;
  }

  private BigDecimal number() {
    var match = NUMBER.matcher(input).region(position, input.length());
    if (!match.lookingAt()) {
      throw invalid();
    }
    position = match.end();
    return new BigDecimal(match.group());
  }

  private Object object(int depth) {
    position++;
    var fields = new LinkedHashMap<String, Object>();
    space();
    if (!take('}')) {
      do {
        space();
        String key = string();
        space();
        require(':');
        fields.put(key, value(depth));
        space();
      } while (take(','));
      require('}');
    }
    return Collections.unmodifiableMap(fields);
  }

  private Object array(int depth) {
    position++;
    var items = new ArrayList<>();
    space();
    if (!take(']')) {
      do {
        items.add(value(depth));
        space();
      } while (take(','));
      require(']');
    }
    return Collections.unmodifiableList(items);
  }

  private String string() {
    require('"');
    var value = new StringBuilder();
    while (position < input.length()) {
      char character = input.charAt(position++);
      if (character == '"') {
        return value.toString();
      }
      if (character < 32) {
        throw invalid();
      }
      value.append(character == '\\' ? escape() : character);
    }
    throw invalid();
  }

  private char escape() {
    if (position == input.length()) {
      throw invalid();
    }
    return escaped(input.charAt(position++));
  }

  private char escaped(char value) {
    return switch (value) {
      case '"' -> '"';
      case '\\' -> '\\';
      case '/' -> '/';
      case 'b' -> '\b';
      case 'f' -> '\f';
      case 'n' -> '\n';
      case 'r' -> '\r';
      case 't' -> '\t';
      case 'u' -> unicode();
      default -> throw invalid();
    };
  }

  private char unicode() {
    if (position + 4 > input.length()) {
      throw invalid();
    }
    int code = 0;
    for (int index = 0; index < 4; index++) {
      char character = input.charAt(position++);
      int digit = character < 128 ? Character.digit(character, 16) : -1;
      if (digit < 0) {
        throw invalid();
      }
      code = code * 16 + digit;
    }
    // JSON escapes contain exactly one UTF-16 code unit.
    return (char) code;
  }
}
