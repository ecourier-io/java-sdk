package io.ecourier.sdk;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Structured invoice or credit note to send. */
public final class InvoiceDocumentData {
  private static final List<String> REQUIRED_FIELDS =
      List.of("type", "id", "issue_date", "currency", "supplier", "customer", "lines", "totals");
  private final OptionalFields optionalFields;
  private final InvoiceDocumentType type;
  private final String id;
  private final String uuid;
  private final LocalDate issueDate;
  private final LocalDate dueDate;
  private final List<InvoiceDocumentReferenceData> invoiceDocumentReferences;
  private final String orderReference;
  private final Currency currency;
  private final InvoicePartyData supplier;
  private final InvoicePartyData customer;
  private final List<InvoiceLineData> lines;
  private final InvoicePaymentData payment;
  private final InvoiceTotalsData totals;

  private InvoiceDocumentData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.type = builder.type;
    this.id = builder.id;
    this.uuid = builder.uuid;
    this.issueDate = builder.issueDate;
    this.dueDate = builder.dueDate;
    this.invoiceDocumentReferences = builder.invoiceDocumentReferences;
    this.orderReference = builder.orderReference;
    this.currency = builder.currency;
    this.supplier = builder.supplier;
    this.customer = builder.customer;
    this.lines = builder.lines;
    this.payment = builder.payment;
    this.totals = builder.totals;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the kind of document} */
  public InvoiceDocumentType getType() {
    return type;
  }

  /** {@return the invoice or credit note number, up to 30 characters} */
  public String getId() {
    return id;
  }

  /**
   * {@return the supplied document UUID in its original spelling, or empty if none was supplied} On
   * NemHandel, eCourier writes the UUID to the document XML and returns it as {@code ubl.uuid}. If
   * you omit it, eCourier generates one. Peppol ignores this field. Resending an invoice with the
   * same UUID can deliver it twice.
   */
  public Optional<String> getUuid() {
    return Optional.ofNullable(uuid);
  }

  /** {@return the date on which the document was issued} */
  public LocalDate getIssueDate() {
    return issueDate;
  }

  /** {@return the date payment is due} */
  public Optional<LocalDate> getDueDate() {
    return Optional.ofNullable(dueDate);
  }

  /** {@return the referenced invoices} */
  public Optional<List<InvoiceDocumentReferenceData>> getInvoiceDocumentReferences() {
    return Optional.ofNullable(invoiceDocumentReferences);
  }

  /** {@return the purchase order reference, up to 100 characters} */
  public Optional<String> getOrderReference() {
    return Optional.ofNullable(orderReference);
  }

  /** {@return the currency of monetary amounts} */
  public Currency getCurrency() {
    return currency;
  }

  /** {@return the supplier issuing the document} */
  public InvoicePartyData getSupplier() {
    return supplier;
  }

  /** {@return the customer receiving the document} */
  public InvoicePartyData getCustomer() {
    return customer;
  }

  /** {@return the invoice lines, at least one} */
  public List<InvoiceLineData> getLines() {
    return lines;
  }

  /** {@return the payment instructions} */
  public Optional<InvoicePaymentData> getPayment() {
    return Optional.ofNullable(payment);
  }

  /** {@return the invoice totals} */
  public InvoiceTotalsData getTotals() {
    return totals;
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("type", type == null ? null : type.value());
    result.put("id", id);
    optionalFields.put(result, "uuid", uuid);
    result.put("issue_date", issueDate == null ? null : issueDate.toString());
    optionalFields.put(result, "due_date", getDueDate().map(LocalDate::toString).orElse(null));
    optionalFields.put(
        result,
        "invoice_document_references",
        invoiceDocumentReferences == null
            ? null
            : invoiceDocumentReferences.stream().map(item -> item.body()).toList());
    optionalFields.put(result, "order_reference", orderReference);
    result.put("currency", currency == null ? null : currency.value());
    result.put("supplier", supplier == null ? null : supplier.body());
    result.put("customer", customer == null ? null : customer.body());
    result.put("lines", lines == null ? null : lines.stream().map(item -> item.body()).toList());
    optionalFields.put(result, "payment", payment == null ? null : payment.body());
    result.put("totals", totals == null ? null : totals.body());
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceDocumentData{type="
        + type
        + ", id="
        + id
        + ", uuid="
        + uuid
        + ", issueDate="
        + issueDate
        + ", dueDate="
        + dueDate
        + ", invoiceDocumentReferences="
        + invoiceDocumentReferences
        + ", orderReference="
        + orderReference
        + ", currency="
        + currency
        + ", supplier="
        + supplier
        + ", customer="
        + customer
        + ", lines="
        + lines
        + ", payment="
        + payment
        + ", totals="
        + totals
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private InvoiceDocumentType type;
    private String id;
    private String uuid;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private List<InvoiceDocumentReferenceData> invoiceDocumentReferences;
    private String orderReference;
    private Currency currency;
    private InvoicePartyData supplier;
    private InvoicePartyData customer;
    private List<InvoiceLineData> lines;
    private InvoicePaymentData payment;
    private InvoiceTotalsData totals;

    private Builder() {}

    /**
     * Sets the kind of document.
     *
     * @param type the value to send
     * @return this builder
     */
    public Builder type(InvoiceDocumentType type) {
      this.type = type;
      present.add("type");
      return this;
    }

    /**
     * Sets the invoice or credit note number, up to 30 characters.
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
     * Sets the document UUID in its original spelling.
     *
     * <p>On NemHandel, eCourier writes the UUID to the document XML and returns it as {@code
     * ubl.uuid}. If you omit it, eCourier generates one. Peppol ignores this field. Resending an
     * invoice with the same UUID can deliver it twice.
     *
     * @param uuid the value to send
     * @return this builder
     */
    public Builder uuid(String uuid) {
      this.uuid = uuid;
      present.add("uuid");
      return this;
    }

    /**
     * Sets the date on which the document was issued.
     *
     * @param issueDate the value to send
     * @return this builder
     */
    public Builder issueDate(LocalDate issueDate) {
      this.issueDate = issueDate;
      present.add("issue_date");
      return this;
    }

    /**
     * Sets the date payment is due.
     *
     * @param dueDate the value to send
     * @return this builder
     */
    public Builder dueDate(LocalDate dueDate) {
      this.dueDate = dueDate;
      present.add("due_date");
      return this;
    }

    /**
     * Sets the referenced invoices.
     *
     * @param invoiceDocumentReferences the value to send
     * @return this builder
     */
    public Builder invoiceDocumentReferences(
        List<InvoiceDocumentReferenceData> invoiceDocumentReferences) {
      this.invoiceDocumentReferences =
          (invoiceDocumentReferences == null ? null : List.copyOf(invoiceDocumentReferences));
      present.add("invoice_document_references");
      return this;
    }

    /**
     * Sets the purchase order reference, up to 100 characters.
     *
     * @param orderReference the value to send
     * @return this builder
     */
    public Builder orderReference(String orderReference) {
      this.orderReference = orderReference;
      present.add("order_reference");
      return this;
    }

    /**
     * Sets the currency of monetary amounts.
     *
     * @param currency the value to send
     * @return this builder
     */
    public Builder currency(Currency currency) {
      this.currency = currency;
      present.add("currency");
      return this;
    }

    /**
     * Sets the supplier issuing the document.
     *
     * @param supplier the value to send
     * @return this builder
     */
    public Builder supplier(InvoicePartyData supplier) {
      this.supplier = supplier;
      present.add("supplier");
      return this;
    }

    /**
     * Sets the customer receiving the document.
     *
     * @param customer the value to send
     * @return this builder
     */
    public Builder customer(InvoicePartyData customer) {
      this.customer = customer;
      present.add("customer");
      return this;
    }

    /**
     * Sets the invoice lines, at least one.
     *
     * @param lines the value to send
     * @return this builder
     */
    public Builder lines(List<InvoiceLineData> lines) {
      this.lines = (lines == null ? null : List.copyOf(lines));
      present.add("lines");
      return this;
    }

    /**
     * Sets the payment instructions.
     *
     * @param payment the value to send
     * @return this builder
     */
    public Builder payment(InvoicePaymentData payment) {
      this.payment = payment;
      present.add("payment");
      return this;
    }

    /**
     * Sets the invoice totals.
     *
     * @param totals the value to send
     * @return this builder
     */
    public Builder totals(InvoiceTotalsData totals) {
      this.totals = totals;
      present.add("totals");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceDocumentData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoiceDocumentData(this);
    }
  }
}
