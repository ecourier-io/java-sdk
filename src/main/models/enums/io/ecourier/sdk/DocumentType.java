package io.ecourier.sdk;

import java.util.Objects;

/** Class of business document. */
public final class DocumentType {
  /** The {@code ApplicationResponse} value. */
  public static final DocumentType APPLICATION_RESPONSE = new DocumentType("ApplicationResponse");

  /** The {@code CreditNote} value. */
  public static final DocumentType CREDIT_NOTE = new DocumentType("CreditNote");

  /** The {@code Invoice} value. */
  public static final DocumentType INVOICE = new DocumentType("Invoice");

  /** The {@code Order} value. */
  public static final DocumentType ORDER = new DocumentType("Order");

  /** The {@code OrderCancellation} value. */
  public static final DocumentType ORDER_CANCELLATION = new DocumentType("OrderCancellation");

  /** The {@code OrderChange} value. */
  public static final DocumentType ORDER_CHANGE = new DocumentType("OrderChange");

  /** The {@code OrderResponse} value. */
  public static final DocumentType ORDER_RESPONSE = new DocumentType("OrderResponse");

  /** The {@code OrderResponseSimple} value. */
  public static final DocumentType ORDER_RESPONSE_SIMPLE = new DocumentType("OrderResponseSimple");

  /** The {@code Reminder} value. */
  public static final DocumentType REMINDER = new DocumentType("Reminder");

  /** The {@code Other} value. */
  public static final DocumentType OTHER = new DocumentType("Other");

  private final String value;

  private DocumentType(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding DocumentType
   */
  public static DocumentType of(String value) {
    return new DocumentType(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof DocumentType that && value.equals(that.value);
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
