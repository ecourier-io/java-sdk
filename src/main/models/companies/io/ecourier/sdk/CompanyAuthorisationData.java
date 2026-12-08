package io.ecourier.sdk;

import java.util.Optional;

/** Details of the agreement authorising service for a company. */
public final class CompanyAuthorisationData {
  private final boolean signed;
  private final Optional<String> signUrl;
  private final Optional<String> redirectUrl;
  private final CompanyAuthorisationSignerData signer;

  CompanyAuthorisationData(Fields fields) {
    signed = fields.required("signed", Fields::bool);
    signUrl = fields.optional("sign_url", Fields::string);
    redirectUrl = fields.optional("redirect_url", Fields::string);
    signer =
        fields.required(
            "signer",
            fields.model(
                CompanyAuthorisationSignerData.class, CompanyAuthorisationSignerData::new));
  }

  /** {@return whether signing completion has been recorded} */
  public boolean getSigned() {
    return signed;
  }

  /** {@return the link to sign an outstanding agreement} */
  public Optional<String> getSignUrl() {
    return signUrl;
  }

  /** {@return the destination after signing when a custom URL is configured} */
  public Optional<String> getRedirectUrl() {
    return redirectUrl;
  }

  /** {@return the person designated to sign the agreement} */
  public CompanyAuthorisationSignerData getSigner() {
    return signer;
  }

  @Override
  public String toString() {
    return "CompanyAuthorisationData{signed="
        + signed
        + ", signUrl="
        + signUrl.orElse(null)
        + ", redirectUrl="
        + redirectUrl.orElse(null)
        + ", signer="
        + signer
        + "}";
  }
}
