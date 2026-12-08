package io.ecourier.sdk;

import java.util.Objects;

/** Language used to render a document. */
public final class Locale {
  /** The {@code da} value. */
  public static final Locale DA = new Locale("da");

  /** The {@code de} value. */
  public static final Locale DE = new Locale("de");

  /** The {@code en} value. */
  public static final Locale EN = new Locale("en");

  /** The {@code nb} value. */
  public static final Locale NB = new Locale("nb");

  /** The {@code sv} value. */
  public static final Locale SV = new Locale("sv");

  private final String value;

  private Locale(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding Locale
   */
  public static Locale of(String value) {
    return new Locale(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Locale that && value.equals(that.value);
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
