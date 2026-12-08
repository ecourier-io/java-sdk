package io.ecourier.sdk;

import java.util.Objects;

/** Outcome of one delivery attempt. */
public final class DocumentAttemptStatus {
  /** The {@code Pending} value. */
  public static final DocumentAttemptStatus PENDING = new DocumentAttemptStatus("Pending");

  /** The {@code Success} value. */
  public static final DocumentAttemptStatus SUCCESS = new DocumentAttemptStatus("Success");

  /** The {@code ValidationError} value. */
  public static final DocumentAttemptStatus VALIDATION_ERROR =
      new DocumentAttemptStatus("ValidationError");

  /** The {@code NetworkError} value. */
  public static final DocumentAttemptStatus NETWORK_ERROR =
      new DocumentAttemptStatus("NetworkError");

  /** The {@code RecipientNotFound} value. */
  public static final DocumentAttemptStatus RECIPIENT_NOT_FOUND =
      new DocumentAttemptStatus("RecipientNotFound");

  /** The {@code ProfileNotSupported} value. */
  public static final DocumentAttemptStatus PROFILE_NOT_SUPPORTED =
      new DocumentAttemptStatus("ProfileNotSupported");

  /** The {@code SenderProfileNotSupported} value. */
  public static final DocumentAttemptStatus SENDER_PROFILE_NOT_SUPPORTED =
      new DocumentAttemptStatus("SenderProfileNotSupported");

  /** The {@code RecipientCertificateInvalid} value. */
  public static final DocumentAttemptStatus RECIPIENT_CERTIFICATE_INVALID =
      new DocumentAttemptStatus("RecipientCertificateInvalid");

  /** The {@code UnknownError} value. */
  public static final DocumentAttemptStatus UNKNOWN_ERROR =
      new DocumentAttemptStatus("UnknownError");

  private final String value;

  private DocumentAttemptStatus(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding DocumentAttemptStatus
   */
  public static DocumentAttemptStatus of(String value) {
    return new DocumentAttemptStatus(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof DocumentAttemptStatus that && value.equals(that.value);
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
