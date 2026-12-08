package io.ecourier.sdk;

import java.util.Objects;

/** Encoding used to submit the document. */
public final class SubmissionFormat {
  /** The {@code XML} value. */
  public static final SubmissionFormat XML = new SubmissionFormat("XML");

  /** The {@code JSON} value. */
  public static final SubmissionFormat JSON = new SubmissionFormat("JSON");

  private final String value;

  private SubmissionFormat(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding SubmissionFormat
   */
  public static SubmissionFormat of(String value) {
    return new SubmissionFormat(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof SubmissionFormat that && value.equals(that.value);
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
