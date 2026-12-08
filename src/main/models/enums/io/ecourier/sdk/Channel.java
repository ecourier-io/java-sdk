package io.ecourier.sdk;

import java.util.Objects;

/** Network used to exchange documents. */
public final class Channel {
  /** The {@code Peppol} value. */
  public static final Channel PEPPOL = new Channel("Peppol");

  /** The {@code NemHandel} value. */
  public static final Channel NEM_HANDEL = new Channel("NemHandel");

  private final String value;

  private Channel(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding Channel
   */
  public static Channel of(String value) {
    return new Channel(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Channel that && value.equals(that.value);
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
