package io.ecourier.sdk;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

final class JsonWriter {
  private static final Pattern WIRE_WORD = Pattern.compile("_([a-z])");
  private final StringBuilder output = new StringBuilder();
  private final StringBuilder path;
  // A model's body has wire names. Its fields are named in errors as a caller wrote them.
  private final boolean model;
  private final ArrayDeque<Container> stack = new ArrayDeque<>();
  // Identity distinguishes a cycle from equal collections and avoids calling their hashCode().
  private final Set<Object> ancestors = Collections.newSetFromMap(new IdentityHashMap<>());

  private static final class Container {
    final Object source;
    final Iterator<?> children;
    final int pathLength;
    int index;

    Container(Object source, Iterator<?> children, int pathLength) {
      this.source = source;
      this.children = children;
      this.pathLength = pathLength;
    }
  }

  private JsonWriter(String root, boolean model) {
    path = new StringBuilder(root);
    this.model = model;
  }

  static byte[] bytes(Object value) {
    return new JsonWriter("json", false).write(value);
  }

  static byte[] model(Map<String, Object> body) {
    return new JsonWriter("", true).write(body);
  }

  private byte[] write(Object value) {
    value(value);
    while (!stack.isEmpty()) {
      advance(stack.element());
    }
    return output.toString().getBytes(StandardCharsets.UTF_8);
  }

  private void value(Object value) {
    if (value instanceof Map<?, ?> fields) {
      open(fields, fields.entrySet().iterator(), '{');
    } else if (value instanceof List<?> list) {
      open(list, list.iterator(), '[');
    } else if (value instanceof String text) {
      quote(text);
    } else if (value == null || value instanceof Boolean || number(value)) {
      output.append(value);
    } else {
      throw invalid();
    }
  }

  private void open(Object source, Iterator<?> children, char delimiter) {
    if (!ancestors.add(source)) {
      throw new IllegalArgumentException("Cyclic JSON value at " + place());
    }
    output.append(delimiter);
    stack.push(new Container(source, children, path.length()));
  }

  private void advance(Container container) {
    path.setLength(container.pathLength);
    if (!container.children.hasNext()) {
      output.append(container.source instanceof Map<?, ?> ? '}' : ']');
      ancestors.remove(container.source);
      stack.pop();
      return;
    }
    if (container.index > 0) {
      output.append(',');
    }
    Object child = container.children.next();
    if (container.source instanceof Map<?, ?>) {
      // Map frames always iterate the source map's entry set.
      member((Map.Entry<?, ?>) child);
    } else {
      path.append('[').append(container.index).append(']');
      value(child);
    }
    container.index++;
  }

  private void member(Map.Entry<?, ?> entry) {
    if (!(entry.getKey() instanceof String field)) {
      throw invalid();
    }
    quote(field);
    output.append(':');
    path.append(path.isEmpty() ? "" : ".").append(field);
    value(entry.getValue());
  }

  private static boolean number(Object value) {
    if (value instanceof Float n) {
      return Float.isFinite(n);
    }
    if (value instanceof Double n) {
      return Double.isFinite(n);
    }
    return value instanceof Byte
        || value instanceof Short
        || value instanceof Integer
        || value instanceof Long
        || value instanceof BigInteger
        || value instanceof BigDecimal;
  }

  private IllegalArgumentException invalid() {
    return new IllegalArgumentException("Invalid JSON value at " + place());
  }

  private String place() {
    if (!model) {
      return path.toString();
    }
    return WIRE_WORD.matcher(path).replaceAll(word -> word.group(1).toUpperCase(Locale.ROOT));
  }

  private void quote(String text) {
    // A lone surrogate in a model's text cannot reach the API as the text the caller gave.
    if (model && Transport.malformed(text)) {
      throw new IllegalArgumentException(place() + " must contain well-formed Unicode");
    }
    output.append('"');
    for (int index = 0; index < text.length(); index++) {
      char character = text.charAt(index);
      if (character == '"' || character == '\\') {
        output.append('\\').append(character);
      } else if (character < 32 || Character.isSurrogate(character)) {
        output.append("\\u").append(HexFormat.of().toHexDigits(character));
      } else {
        output.append(character);
      }
    }
    output.append('"');
  }
}
