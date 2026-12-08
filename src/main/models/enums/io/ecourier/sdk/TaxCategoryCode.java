package io.ecourier.sdk;

import java.util.Objects;

/** VAT category of an invoice line. */
public final class TaxCategoryCode {
  /** The {@code S} value. */
  public static final TaxCategoryCode S = new TaxCategoryCode("S");

  /** The {@code AA} value. */
  public static final TaxCategoryCode AA = new TaxCategoryCode("AA");

  /** The {@code Z} value. */
  public static final TaxCategoryCode Z = new TaxCategoryCode("Z");

  /** The {@code E} value. */
  public static final TaxCategoryCode E = new TaxCategoryCode("E");

  /** The {@code AE} value. */
  public static final TaxCategoryCode AE = new TaxCategoryCode("AE");

  /** The {@code K} value. */
  public static final TaxCategoryCode K = new TaxCategoryCode("K");

  /** The {@code G} value. */
  public static final TaxCategoryCode G = new TaxCategoryCode("G");

  /** The {@code O} value. */
  public static final TaxCategoryCode O = new TaxCategoryCode("O");

  /** The {@code L} value. */
  public static final TaxCategoryCode L = new TaxCategoryCode("L");

  /** The {@code M} value. */
  public static final TaxCategoryCode M = new TaxCategoryCode("M");

  private final String value;

  private TaxCategoryCode(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding TaxCategoryCode
   */
  public static TaxCategoryCode of(String value) {
    return new TaxCategoryCode(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof TaxCategoryCode that && value.equals(that.value);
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
