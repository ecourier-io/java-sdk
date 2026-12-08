package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** Companies registered in the current workspace. */
public final class CompaniesResource {
  private final Transport transport;

  CompaniesResource(Transport transport) {
    this.transport = transport;
  }

  /**
   * Lists companies without fetching a page until it is used.
   *
   * @return the paginator for all companies
   */
  public EcourierPaginator<CompanyListItemData> list() {
    return list(CompaniesListOptions.builder().build());
  }

  /**
   * Lists the companies that match the filters, loading pages on demand.
   *
   * @param options filters and page size
   * @return a lazy paginator
   */
  public EcourierPaginator<CompanyListItemData> list(CompaniesListOptions options) {
    java.util.Objects.requireNonNull(options);
    return new EcourierPaginator<>(
        (number, metadata) ->
            Fields.pageResponse(
                transport.request(
                    "GET", "/companies", RequestOptions.forPage(options.filters, number)),
                CompanyListItemData.class,
                CompanyListItemData::new,
                metadata));
  }

  /**
   * Retrieves a company and its registered participants.
   *
   * @param company eCourier company identifier
   * @return the company details
   */
  public CompanyData find(String company) {
    return Fields.response(get(company), CompanyData.class, CompanyData::new);
  }

  /**
   * Retrieves the HTTP response for the company details request.
   *
   * @param company eCourier company identifier
   * @return the response, including the original body bytes
   */
  public HttpResponse<byte[]> get(String company) {
    return transport.get("/companies/" + Transport.segment(company));
  }

  /**
   * Registers a company using the team's signing flow. For standard signing, provide a signer,
   * direct the customer to the returned signing URL and wait for signed status before creating
   * participants. For custom signing, upload the signed PDF separately. For intermediary teams,
   * participant registration can begin as soon as the company exists.
   *
   * @param company company registration and signing details
   * @return the registered company
   */
  public CompanyData create(CreateCompanyData company) {
    return submit("POST", "/companies", RequestOptions.builder().json(company.body()).build());
  }

  /**
   * Changes the company's registered details.
   *
   * @param company eCourier company identifier
   * @param data new company details
   * @return the updated company
   */
  public CompanyData update(String company, UpdateCompanyData data) {
    return submit(
        "PATCH",
        "/companies/" + Transport.segment(company),
        RequestOptions.builder().json(data.body()).build());
  }

  /**
   * Uploads a signed agreement for a team with a Custom Signing Agreement. The PDF may be up to 1
   * MB. A successful upload marks the authorisation as signed and allows the team to request
   * participant creation while staff review is pending. An existing agreement cannot be replaced.
   *
   * @param company eCourier company identifier
   * @param data PDF and identity of the signer
   * @return the updated company
   * @throws ValidationException if an authorisation already exists (HTTP 422)
   */
  public CompanyData submitAuthorisationPdf(String company, SubmitAuthorisationPdfData data) {
    return submit(
        "POST",
        "/companies/" + Transport.segment(company) + "/authorisation/pdf",
        Multipart.agreement(data));
  }

  /**
   * Soft-deletes the company and its child companies. Deletion fails if any company in the tree
   * still has participants.
   *
   * @param company eCourier company identifier
   */
  public void delete(String company) {
    transport.request(
        "DELETE", "/companies/" + Transport.segment(company), RequestOptions.builder().build());
  }

  private CompanyData submit(String method, String path, RequestOptions options) {
    return Fields.response(
        transport.request(method, path, options), CompanyData.class, CompanyData::new);
  }
}
