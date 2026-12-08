package io.ecourier.sdk;

import java.util.Collections;
import java.util.Map;

/** Changes a company's registered details. */
public final class UpdateCompanyData {
  private final String name;

  private UpdateCompanyData(Builder builder) {
    this.name = builder.name;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the legal name, up to 255 characters} */
  public String getName() {
    return name;
  }

  Map<String, Object> body() {
    return Collections.singletonMap("name", name);
  }

  @Override
  public String toString() {
    return "UpdateCompanyData{name=" + name + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private String name;
    private boolean nameSet;

    private Builder() {}

    /**
     * Sets the legal name, up to 255 characters.
     *
     * @param name the value to send
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      nameSet = true;
      return this;
    }

    /** {@return the immutable request} */
    public UpdateCompanyData build() {
      if (!nameSet) {
        throw new IllegalArgumentException("Missing field name");
      }
      return new UpdateCompanyData(this);
    }
  }
}
