package io.ecourier.sdk;

import java.util.Objects;

/** Payment means identified by its UN/EDIFACT code. */
public final class PaymentMeansCode {
  /** Credit transfer (code 30). Set the account scheme to {@code IBAN}. */
  public static final PaymentMeansCode CREDIT_TRANSFER = new PaymentMeansCode("30");

  /** Bank transfer (code 31). Set the account scheme to {@code IBAN} and the bank ID to the BIC. */
  public static final PaymentMeansCode DEBIT_TRANSFER = new PaymentMeansCode("31");

  /**
   * Domestic bank transfer (code 42). For a Danish account use {@code DK:BBAN} and supply the
   * four-digit registration number as the bank ID.
   */
  public static final PaymentMeansCode PAYMENT_TO_ACCOUNT = new PaymentMeansCode("42");

  private final String value;

  private PaymentMeansCode(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding PaymentMeansCode
   */
  public static PaymentMeansCode of(String value) {
    return new PaymentMeansCode(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof PaymentMeansCode that && value.equals(that.value);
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
