package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Identifies the person signing a company's agreement. */
public final class CompanyAuthorisationSignerData {
  private final String firstName;
  private final String lastName;
  private final String title;

  private CompanyAuthorisationSignerData(Builder builder) {
    this.firstName = builder.firstName;
    this.lastName = builder.lastName;
    this.title = builder.title;
  }

  CompanyAuthorisationSignerData(Fields fields) {
    this(
        builder()
            .firstName(fields.required("first_name", Fields::string))
            .lastName(fields.required("last_name", Fields::string))
            .title(fields.required("title", Fields::string)));
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the given name, up to 255 characters} */
  public String getFirstName() {
    return firstName;
  }

  /** {@return the family name, up to 255 characters} */
  public String getLastName() {
    return lastName;
  }

  /** {@return the job title, up to 255 characters} */
  public String getTitle() {
    return title;
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("first_name", firstName);
    result.put("last_name", lastName);
    result.put("title", title);
    return result;
  }

  @Override
  public String toString() {
    return "CompanyAuthorisationSignerData{firstName="
        + firstName
        + ", lastName="
        + lastName
        + ", title="
        + title
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String firstName;
    private String lastName;
    private String title;

    private Builder() {}

    /**
     * Sets the given name, up to 255 characters.
     *
     * @param firstName the value to send
     * @return this builder
     */
    public Builder firstName(String firstName) {
      this.firstName = firstName;
      present.add("first_name");
      return this;
    }

    /**
     * Sets the family name, up to 255 characters.
     *
     * @param lastName the value to send
     * @return this builder
     */
    public Builder lastName(String lastName) {
      this.lastName = lastName;
      present.add("last_name");
      return this;
    }

    /**
     * Sets the job title, up to 255 characters.
     *
     * @param title the value to send
     * @return this builder
     */
    public Builder title(String title) {
      this.title = title;
      present.add("title");
      return this;
    }

    /** {@return the immutable request} */
    public CompanyAuthorisationSignerData build() {
      for (String required : List.of("first_name", "last_name", "title")) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new CompanyAuthorisationSignerData(this);
    }
  }
}
