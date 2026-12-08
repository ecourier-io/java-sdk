package io.ecourier.sdk;

import java.util.Objects;

/** Scheme identifying a payment account. */
public final class AccountSchemeId {
  /** The {@code IBAN} value. */
  public static final AccountSchemeId IBAN = new AccountSchemeId("IBAN");

  /** The {@code DK:BBAN} value. */
  public static final AccountSchemeId DK_BBAN = new AccountSchemeId("DK:BBAN");

  private final String value;

  private AccountSchemeId(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding AccountSchemeId
   */
  public static AccountSchemeId of(String value) {
    return new AccountSchemeId(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof AccountSchemeId that && value.equals(that.value);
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
