package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A participant address qualified by its issuing scheme. */
public final class ParticipantIdentifier {
  private final IdentifierScheme scheme;
  private final String id;

  private ParticipantIdentifier(Builder builder) {
    this.scheme = builder.scheme;
    this.id = builder.id;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the identifier scheme} */
  public IdentifierScheme getScheme() {
    return scheme;
  }

  /** {@return the identifier within the scheme, up to 50 characters} */
  public String getId() {
    return id;
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("scheme", scheme == null ? null : scheme.value());
    result.put("id", id);
    return result;
  }

  @Override
  public String toString() {
    return "ParticipantIdentifier{scheme=" + scheme + ", id=" + id + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private IdentifierScheme scheme;
    private String id;

    private Builder() {}

    /**
     * Sets the identifier scheme.
     *
     * @param scheme the value to send
     * @return this builder
     */
    public Builder scheme(IdentifierScheme scheme) {
      this.scheme = scheme;
      present.add("scheme");
      return this;
    }

    /**
     * Sets the identifier within the scheme, up to 50 characters.
     *
     * @param id the value to send
     * @return this builder
     */
    public Builder id(String id) {
      this.id = id;
      present.add("id");
      return this;
    }

    /** {@return the immutable request} */
    public ParticipantIdentifier build() {
      for (String required : List.of("scheme", "id")) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new ParticipantIdentifier(this);
    }
  }
}
