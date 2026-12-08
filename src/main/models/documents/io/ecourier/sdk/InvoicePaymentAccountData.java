package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** The account used for an invoice payment. */
public final class InvoicePaymentAccountData {
  private static final List<String> REQUIRED_FIELDS = List.of("id", "scheme");
  private final OptionalFields optionalFields;
  private final String id;
  private final AccountSchemeId scheme;
  private final String bankId;
  private final String bankName;

  private InvoicePaymentAccountData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.id = builder.id;
    this.scheme = builder.scheme;
    this.bankId = builder.bankId;
    this.bankName = builder.bankName;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the account identifier, up to 100 characters} */
  public String getId() {
    return id;
  }

  /** {@return the scheme identifying the account} */
  public AccountSchemeId getScheme() {
    return scheme;
  }

  /** {@return the bank identifier, up to 100 characters} */
  public Optional<String> getBankId() {
    return Optional.ofNullable(bankId);
  }

  /** {@return the bank name, up to 200 characters} */
  public Optional<String> getBankName() {
    return Optional.ofNullable(bankName);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("id", id);
    result.put("scheme", scheme == null ? null : scheme.value());
    optionalFields.put(result, "bank_id", bankId);
    optionalFields.put(result, "bank_name", bankName);
    return result;
  }

  @Override
  public String toString() {
    return "InvoicePaymentAccountData{id="
        + id
        + ", scheme="
        + scheme
        + ", bankId="
        + bankId
        + ", bankName="
        + bankName
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String id;
    private AccountSchemeId scheme;
    private String bankId;
    private String bankName;

    private Builder() {}

    /**
     * Sets the account identifier, up to 100 characters.
     *
     * @param id the value to send
     * @return this builder
     */
    public Builder id(String id) {
      this.id = id;
      present.add("id");
      return this;
    }

    /**
     * Sets the scheme identifying the account.
     *
     * @param scheme the value to send
     * @return this builder
     */
    public Builder scheme(AccountSchemeId scheme) {
      this.scheme = scheme;
      present.add("scheme");
      return this;
    }

    /**
     * Sets the bank identifier, up to 100 characters.
     *
     * @param bankId the value to send
     * @return this builder
     */
    public Builder bankId(String bankId) {
      this.bankId = bankId;
      present.add("bank_id");
      return this;
    }

    /**
     * Sets the bank name, up to 200 characters.
     *
     * @param bankName the value to send
     * @return this builder
     */
    public Builder bankName(String bankName) {
      this.bankName = bankName;
      present.add("bank_name");
      return this;
    }

    /** {@return the immutable request} */
    public InvoicePaymentAccountData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoicePaymentAccountData(this);
    }
  }
}
