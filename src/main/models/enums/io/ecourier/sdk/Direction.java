package io.ecourier.sdk;

import java.util.Objects;

/** Direction of document exchange. */
public final class Direction {
  /** The {@code Send} value. */
  public static final Direction SEND = new Direction("Send");

  /** The {@code Receive} value. */
  public static final Direction RECEIVE = new Direction("Receive");

  private final String value;

  private Direction(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding Direction
   */
  public static Direction of(String value) {
    return new Direction(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Direction that && value.equals(that.value);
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
