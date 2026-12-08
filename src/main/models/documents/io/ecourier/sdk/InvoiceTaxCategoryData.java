package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Tax treatment of an invoice line. */
public final class InvoiceTaxCategoryData {
  private static final List<String> REQUIRED_FIELDS = List.of("code");
  private final OptionalFields optionalFields;
  private final TaxCategoryCode code;
  private final String percent;
  private final String exemptionReason;
  private final String taxAmount;

  private InvoiceTaxCategoryData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.code = builder.code;
    this.percent = builder.percent;
    this.exemptionReason = builder.exemptionReason;
    this.taxAmount = builder.taxAmount;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the VAT category} */
  public TaxCategoryCode getCode() {
    return code;
  }

  /** {@return the decimal VAT percentage from 0 to 100} */
  public Optional<String> getPercent() {
    return Optional.ofNullable(percent);
  }

  /** {@return the exemption reason, up to 500 characters} */
  public Optional<String> getExemptionReason() {
    return Optional.ofNullable(exemptionReason);
  }

  /** {@return the signed decimal tax amount, up to 50 characters} */
  public Optional<String> getTaxAmount() {
    return Optional.ofNullable(taxAmount);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("code", code == null ? null : code.value());
    optionalFields.put(result, "percent", percent);
    optionalFields.put(result, "exemption_reason", exemptionReason);
    optionalFields.put(result, "tax_amount", taxAmount);
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceTaxCategoryData{code="
        + code
        + ", percent="
        + percent
        + ", exemptionReason="
        + exemptionReason
        + ", taxAmount="
        + taxAmount
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private TaxCategoryCode code;
    private String percent;
    private String exemptionReason;
    private String taxAmount;

    private Builder() {}

    /**
     * Sets the VAT category.
     *
     * @param code the value to send
     * @return this builder
     */
    public Builder code(TaxCategoryCode code) {
      this.code = code;
      present.add("code");
      return this;
    }

    /**
     * Sets the decimal VAT percentage from 0 to 100.
     *
     * @param percent the value to send
     * @return this builder
     */
    public Builder percent(String percent) {
      this.percent = percent;
      present.add("percent");
      return this;
    }

    /**
     * Sets the exemption reason, up to 500 characters.
     *
     * @param exemptionReason the value to send
     * @return this builder
     */
    public Builder exemptionReason(String exemptionReason) {
      this.exemptionReason = exemptionReason;
      present.add("exemption_reason");
      return this;
    }

    /**
     * Sets the signed decimal tax amount, up to 50 characters.
     *
     * @param taxAmount the value to send
     * @return this builder
     */
    public Builder taxAmount(String taxAmount) {
      this.taxAmount = taxAmount;
      present.add("tax_amount");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceTaxCategoryData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoiceTaxCategoryData(this);
    }
  }
}
