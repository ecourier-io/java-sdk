package io.ecourier.sdk;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Remembers which optional setters were called, including those explicitly set to null. */
final class OptionalFields {
  private final Set<String> names;

  OptionalFields(Set<String> supplied, Collection<String> required) {
    names = new HashSet<>(supplied);
    names.removeAll(required);
  }

  void put(Map<String, Object> body, String name, Object value) {
    if (names.contains(name)) {
      body.put(name, value);
    }
  }
}
