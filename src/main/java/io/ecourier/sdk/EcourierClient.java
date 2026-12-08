package io.ecourier.sdk;

import java.util.Objects;

/** A reusable, thread-safe client for eCourier. */
public final class EcourierClient {
  private final ParticipantsResource participants;
  private final LookupResource lookup;
  private final Transport transport;
  private final DocumentsResource documents;
  private final CompaniesResource companies;

  /**
   * Connects to the default API.
   *
   * @param apiKey the key selecting the account and test or live mode
   */
  public EcourierClient(String apiKey) {
    this(apiKey, EcourierClientOptions.builder().build());
  }

  /**
   * Creates a client with custom connection settings.
   *
   * @param apiKey the key selecting the account and test or live mode
   * @param options the connection settings
   */
  public EcourierClient(String apiKey, EcourierClientOptions options) {
    transport = new Transport(apiKey, Objects.requireNonNull(options));
    documents = new DocumentsResource(transport);
    participants = new ParticipantsResource(transport);
    lookup = new LookupResource(transport);
    companies = new CompaniesResource(transport);
  }

  /** {@return the company's registration and authorisation operations} */
  public CompaniesResource companies() {
    return companies;
  }

  /** {@return document submission, retrieval and acknowledgement operations} */
  public DocumentsResource documents() {
    return documents;
  }

  /**
   * Sends an additional API request.
   *
   * @param method HTTP method
   * @param path path under the configured base URL
   * @return the complete HTTP response
   */
  public java.net.http.HttpResponse<byte[]> request(String method, String path) {
    return request(method, path, RequestOptions.builder().build());
  }

  /**
   * Sends an additional request with query parameters, headers or a body.
   *
   * @param method HTTP method
   * @param path path under the configured base URL
   * @param options request options
   * @return the complete HTTP response
   */
  public java.net.http.HttpResponse<byte[]> request(
      String method, String path, RequestOptions options) {
    return transport.request(method, path, Objects.requireNonNull(options));
  }

  /** {@return network participant registrations} */
  public ParticipantsResource participants() {
    return participants;
  }

  /** {@return network directory lookups} */
  public LookupResource lookup() {
    return lookup;
  }
}
