package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Registers a company under the team's configured signing flow. */
public final class CreateCompanyData {
  private static final List<String> REQUIRED_FIELDS = List.of("name", "country", "company_no");
  private final OptionalFields optionalFields;
  private final String name;
  private final String country;
  private final String companyNo;
  private final CompanyAuthorisationSignerData signer;
  private final String redirectUrl;

  private CreateCompanyData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.name = builder.name;
    this.country = builder.country;
    this.companyNo = builder.companyNo;
    this.signer = builder.signer;
    this.redirectUrl = builder.redirectUrl;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the legal name, up to 255 characters} */
  public String getName() {
    return name;
  }

  /** {@return the country of registration} */
  public String getCountry() {
    return country;
  }

  /** {@return the registration number, up to 255 characters} */
  public String getCompanyNo() {
    return companyNo;
  }

  /** {@return the person designated to sign} */
  public Optional<CompanyAuthorisationSignerData> getSigner() {
    return Optional.ofNullable(signer);
  }

  /** {@return the HTTPS destination after signing, up to 2048 characters} */
  public Optional<String> getRedirectUrl() {
    return Optional.ofNullable(redirectUrl);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("name", name);
    result.put("country", country);
    result.put("company_no", companyNo);
    optionalFields.put(result, "signer", signer == null ? null : signer.body());
    optionalFields.put(result, "redirect_url", redirectUrl);
    return result;
  }

  @Override
  public String toString() {
    return "CreateCompanyData{name="
        + name
        + ", country="
        + country
        + ", companyNo="
        + companyNo
        + ", signer="
        + signer
        + ", redirectUrl="
        + redirectUrl
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String name;
    private String country;
    private String companyNo;
    private CompanyAuthorisationSignerData signer;
    private String redirectUrl;

    private Builder() {}

    /**
     * Sets the legal name, up to 255 characters.
     *
     * @param name the value to send
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      present.add("name");
      return this;
    }

    /**
     * Sets the country of registration.
     *
     * @param country the value to send
     * @return this builder
     */
    public Builder country(String country) {
      this.country = country;
      present.add("country");
      return this;
    }

    /**
     * Sets the registration number, up to 255 characters.
     *
     * @param companyNo the value to send
     * @return this builder
     */
    public Builder companyNo(String companyNo) {
      this.companyNo = companyNo;
      present.add("company_no");
      return this;
    }

    /**
     * Sets the signer. Required for standard signing and optional for custom or intermediary
     * signing.
     *
     * @param signer the value to send
     * @return this builder
     */
    public Builder signer(CompanyAuthorisationSignerData signer) {
      this.signer = signer;
      present.add("signer");
      return this;
    }

    /**
     * Sets the HTTPS destination after signing, up to 2048 characters.
     *
     * @param redirectUrl the value to send
     * @return this builder
     */
    public Builder redirectUrl(String redirectUrl) {
      this.redirectUrl = redirectUrl;
      present.add("redirect_url");
      return this;
    }

    /** {@return the immutable request} */
    public CreateCompanyData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new CreateCompanyData(this);
    }
  }
}
