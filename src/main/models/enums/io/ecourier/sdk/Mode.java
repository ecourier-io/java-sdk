package io.ecourier.sdk;

import java.util.Objects;

/** Selects the live or test environment. */
public final class Mode {
  /** The {@code Live} value. */
  public static final Mode LIVE = new Mode("Live");

  /** The {@code Test} value. */
  public static final Mode TEST = new Mode("Test");

  private final String value;

  private Mode(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding Mode
   */
  public static Mode of(String value) {
    return new Mode(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Mode that && value.equals(that.value);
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
