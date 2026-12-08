package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Payment instructions and terms. */
public final class InvoicePaymentData {
  private final Set<String> present;
  private final List<InvoicePaymentMeansData> paymentMeans;
  private final String paymentTermsNote;

  private InvoicePaymentData(Builder builder) {
    present = Set.copyOf(builder.present);
    this.paymentMeans = builder.paymentMeans;
    this.paymentTermsNote = builder.paymentTermsNote;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the available payment methods} */
  public Optional<List<InvoicePaymentMeansData>> getPaymentMeans() {
    return Optional.ofNullable(paymentMeans);
  }

  /** {@return the payment terms, up to 1000 characters} */
  public Optional<String> getPaymentTermsNote() {
    return Optional.ofNullable(paymentTermsNote);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put(
        "payment_means",
        paymentMeans == null ? null : paymentMeans.stream().map(item -> item.body()).toList());
    result.put("payment_terms_note", paymentTermsNote);
    result.keySet().retainAll(present);
    return result;
  }

  @Override
  public String toString() {
    return "InvoicePaymentData{paymentMeans="
        + paymentMeans
        + ", paymentTermsNote="
        + paymentTermsNote
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private List<InvoicePaymentMeansData> paymentMeans;
    private String paymentTermsNote;

    private Builder() {}

    /**
     * Sets the available payment methods.
     *
     * @param paymentMeans the value to send
     * @return this builder
     */
    public Builder paymentMeans(List<InvoicePaymentMeansData> paymentMeans) {
      this.paymentMeans = (paymentMeans == null ? null : List.copyOf(paymentMeans));
      present.add("payment_means");
      return this;
    }

    /**
     * Sets the payment terms, up to 1000 characters.
     *
     * @param paymentTermsNote the value to send
     * @return this builder
     */
    public Builder paymentTermsNote(String paymentTermsNote) {
      this.paymentTermsNote = paymentTermsNote;
      present.add("payment_terms_note");
      return this;
    }

    /** {@return the immutable request} */
    public InvoicePaymentData build() {
      return new InvoicePaymentData(this);
    }
  }
}
