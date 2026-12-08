package io.ecourier.sdk;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Uploads a signed agreement for a custom signing flow. */
public final class SubmitAuthorisationPdfData {
  private final byte[] pdf;
  private final CompanyAuthorisationSignerData signer;

  private SubmitAuthorisationPdfData(Builder builder) {
    this.pdf = builder.pdf;
    this.signer = builder.signer;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the signed PDF, up to 1 MB} */
  public byte[] getPdf() {
    return (pdf == null ? null : pdf.clone());
  }

  /** {@return the person who signed the agreement} */
  public CompanyAuthorisationSignerData getSigner() {
    return signer;
  }

  @Override
  public String toString() {
    return "SubmitAuthorisationPdfData{pdf="
        + (pdf == null ? null : pdf.length + " bytes")
        + ", signer="
        + signer
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private byte[] pdf;
    private CompanyAuthorisationSignerData signer;

    private Builder() {}

    /**
     * Sets the signed PDF, up to 1 MB.
     *
     * @param pdf the value to send
     * @return this builder
     */
    public Builder pdf(byte[] pdf) {
      this.pdf = (pdf == null ? null : pdf.clone());
      present.add("pdf");
      return this;
    }

    /**
     * Sets the person who signed the agreement.
     *
     * @param signer the value to send
     * @return this builder
     */
    public Builder signer(CompanyAuthorisationSignerData signer) {
      this.signer = signer;
      present.add("signer");
      return this;
    }

    /** {@return the immutable request} */
    public SubmitAuthorisationPdfData build() {
      for (String required : List.of("pdf", "signer")) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new SubmitAuthorisationPdfData(this);
    }
  }
}
