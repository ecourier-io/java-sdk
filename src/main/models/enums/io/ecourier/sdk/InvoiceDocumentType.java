package io.ecourier.sdk;

import java.util.Objects;

/** Document kind for a structured invoice submission. */
public final class InvoiceDocumentType {
  /** The {@code Invoice} value. */
  public static final InvoiceDocumentType INVOICE = new InvoiceDocumentType("Invoice");

  /** The {@code CreditNote} value. */
  public static final InvoiceDocumentType CREDIT_NOTE = new InvoiceDocumentType("CreditNote");

  private final String value;

  private InvoiceDocumentType(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding InvoiceDocumentType
   */
  public static InvoiceDocumentType of(String value) {
    return new InvoiceDocumentType(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof InvoiceDocumentType that && value.equals(that.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return value;
  }
}
