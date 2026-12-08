package io.ecourier.sdk;

import java.util.Objects;

/** Lifecycle status of a document. */
public final class DocumentStatus {
  /** The {@code Pending} value. */
  public static final DocumentStatus PENDING = new DocumentStatus("Pending");

  /** The {@code Ready} value. */
  public static final DocumentStatus READY = new DocumentStatus("Ready");

  /** The {@code Delivered} value. */
  public static final DocumentStatus DELIVERED = new DocumentStatus("Delivered");

  /** The {@code Failed} value. */
  public static final DocumentStatus FAILED = new DocumentStatus("Failed");

  private final String value;

  private DocumentStatus(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding DocumentStatus
   */
  public static DocumentStatus of(String value) {
    return new DocumentStatus(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof DocumentStatus that && value.equals(that.value);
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
