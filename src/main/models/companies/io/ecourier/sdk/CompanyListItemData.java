package io.ecourier.sdk;

/** A company in a page of registrations. */
public final class CompanyListItemData {
  private final String id;
  private final String name;
  private final String country;
  private final String companyNo;
  private final String webUrl;

  CompanyListItemData(Fields fields) {
    id = fields.required("id", Fields::string);
    name = fields.required("name", Fields::string);
    country = fields.required("country", Fields::string);
    companyNo = fields.required("company_no", Fields::string);
    webUrl = fields.required("web_url", Fields::string);
  }

  /** {@return the company identifier} */
  public String getId() {
    return id;
  }

  /** {@return the legal name} */
  public String getName() {
    return name;
  }

  /** {@return the country of registration} */
  public String getCountry() {
    return country;
  }

  /** {@return the registration number} */
  public String getCompanyNo() {
    return companyNo;
  }

  /** {@return the company page in the eCourier portal} */
  public String getWebUrl() {
    return webUrl;
  }

  @Override
  public String toString() {
    return "CompanyListItemData{id="
        + id
        + ", name="
        + name
        + ", country="
        + country
        + ", companyNo="
        + companyNo
        + ", webUrl="
        + webUrl
        + "}";
  }
}
