package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Monetary totals in the invoice currency. */
public final class InvoiceTotalsData {
  private final String subtotalAmount;
  private final String taxAmount;
  private final String totalAmount;

  private InvoiceTotalsData(Builder builder) {
    this.subtotalAmount = builder.subtotalAmount;
    this.taxAmount = builder.taxAmount;
    this.totalAmount = builder.totalAmount;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the signed decimal amount excluding tax, up to 50 characters} */
  public String getSubtotalAmount() {
    return subtotalAmount;
  }

  /** {@return the signed decimal tax amount, up to 50 characters} */
  public String getTaxAmount() {
    return taxAmount;
  }

  /** {@return the signed decimal amount including tax, up to 50 characters} */
  public String getTotalAmount() {
    return totalAmount;
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("subtotal_amount", subtotalAmount);
    result.put("tax_amount", taxAmount);
    result.put("total_amount", totalAmount);
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceTotalsData{subtotalAmount="
        + subtotalAmount
        + ", taxAmount="
        + taxAmount
        + ", totalAmount="
        + totalAmount
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String subtotalAmount;
    private String taxAmount;
    private String totalAmount;

    private Builder() {}

    /**
     * Sets the signed decimal amount excluding tax, up to 50 characters.
     *
     * @param subtotalAmount the value to send
     * @return this builder
     */
    public Builder subtotalAmount(String subtotalAmount) {
      this.subtotalAmount = subtotalAmount;
      present.add("subtotal_amount");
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

    /**
     * Sets the signed decimal amount including tax, up to 50 characters.
     *
     * @param totalAmount the value to send
     * @return this builder
     */
    public Builder totalAmount(String totalAmount) {
      this.totalAmount = totalAmount;
      present.add("total_amount");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceTotalsData build() {
      for (String required : List.of("subtotal_amount", "tax_amount", "total_amount")) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoiceTotalsData(this);
    }
  }
}
