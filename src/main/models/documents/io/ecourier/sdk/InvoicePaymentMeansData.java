package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** An account and payment method for settling an invoice. */
public final class InvoicePaymentMeansData {
  private static final List<String> REQUIRED_FIELDS = List.of("code", "account");
  private final OptionalFields optionalFields;
  private final Integer id;
  private final PaymentMeansCode code;
  private final InvoicePaymentAccountData account;
  private final String remittanceText;

  private InvoicePaymentMeansData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.id = builder.id;
    this.code = builder.code;
    this.account = builder.account;
    this.remittanceText = builder.remittanceText;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * On NemHandel, set the sequence number when the invoice has more than one payment means. On
   * Peppol, omit it unless the recipient needs it.
   *
   * @return the payment means sequence number (maximum 100), if supplied
   */
  public Optional<Integer> getId() {
    return Optional.ofNullable(id);
  }

  /** {@return the payment means code} */
  public PaymentMeansCode getCode() {
    return code;
  }

  /** {@return the payment account} */
  public InvoicePaymentAccountData getAccount() {
    return account;
  }

  /**
   * {@return the remittance information, up to 200 characters (20 for {@code DK:BBAN} accounts on
   * NemHandel)}
   */
  public Optional<String> getRemittanceText() {
    return Optional.ofNullable(remittanceText);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    optionalFields.put(result, "id", id);
    result.put("code", code == null ? null : code.value());
    result.put("account", account == null ? null : account.body());
    optionalFields.put(result, "remittance_text", remittanceText);
    return result;
  }

  @Override
  public String toString() {
    return "InvoicePaymentMeansData{id="
        + id
        + ", code="
        + code
        + ", account="
        + account
        + ", remittanceText="
        + remittanceText
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private Integer id;
    private PaymentMeansCode code;
    private InvoicePaymentAccountData account;
    private String remittanceText;

    private Builder() {}

    /**
     * Sets the payment means sequence number. On NemHandel, set it when the invoice has more than
     * one payment means. On Peppol, omit it unless the recipient needs it.
     *
     * @param id the sequence number, at most 100
     * @return this builder
     */
    public Builder id(Integer id) {
      this.id = id;
      present.add("id");
      return this;
    }

    /**
     * Sets the payment means code.
     *
     * @param code the value to send
     * @return this builder
     */
    public Builder code(PaymentMeansCode code) {
      this.code = code;
      present.add("code");
      return this;
    }

    /**
     * Sets the payment account.
     *
     * @param account the value to send
     * @return this builder
     */
    public Builder account(InvoicePaymentAccountData account) {
      this.account = account;
      present.add("account");
      return this;
    }

    /**
     * Sets the remittance information, up to 200 characters (20 for {@code DK:BBAN} accounts on
     * NemHandel).
     *
     * @param remittanceText the value to send
     * @return this builder
     */
    public Builder remittanceText(String remittanceText) {
      this.remittanceText = remittanceText;
      present.add("remittance_text");
      return this;
    }

    /** {@return the immutable request} */
    public InvoicePaymentMeansData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoicePaymentMeansData(this);
    }
  }
}
