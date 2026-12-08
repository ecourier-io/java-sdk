package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Contact details for an invoice party. */
public final class InvoiceContactData {
  private final Set<String> present;
  private final String name;
  private final String email;
  private final String phone;

  private InvoiceContactData(Builder builder) {
    present = Set.copyOf(builder.present);
    this.name = builder.name;
    this.email = builder.email;
    this.phone = builder.phone;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the contact name, up to 200 characters} */
  public Optional<String> getName() {
    return Optional.ofNullable(name);
  }

  /** {@return the email address, up to 200 characters} */
  public Optional<String> getEmail() {
    return Optional.ofNullable(email);
  }

  /** {@return the telephone number, up to 50 characters} */
  public Optional<String> getPhone() {
    return Optional.ofNullable(phone);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("name", name);
    result.put("email", email);
    result.put("phone", phone);
    result.keySet().retainAll(present);
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceContactData{name=" + name + ", email=" + email + ", phone=" + phone + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String name;
    private String email;
    private String phone;

    private Builder() {}

    /**
     * Sets the contact name, up to 200 characters.
     *
     * @param name the value to send
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      present.add("name");
      return this;
    }

    /**
     * Sets the email address, up to 200 characters.
     *
     * @param email the value to send
     * @return this builder
     */
    public Builder email(String email) {
      this.email = email;
      present.add("email");
      return this;
    }

    /**
     * Sets the telephone number, up to 50 characters.
     *
     * @param phone the value to send
     * @return this builder
     */
    public Builder phone(String phone) {
      this.phone = phone;
      present.add("phone");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceContactData build() {
      return new InvoiceContactData(this);
    }
  }
}
