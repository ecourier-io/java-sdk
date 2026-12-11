package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** Registration and management of network participants. */
public final class ParticipantsResource {
  private final Transport transport;

  ParticipantsResource(Transport transport) {
    this.transport = transport;
  }

  /**
   * Lists matching records, fetching each page only as it is reached.
   *
   * @return a lazy paginator
   */
  public EcourierPaginator<ParticipantData> list() {
    return list(ParticipantsListOptions.builder().build());
  }

  /**
   * Lists matching records, fetching each page only as it is reached.
   *
   * @param options filters and page size
   * @return a lazy paginator
   */
  public EcourierPaginator<ParticipantData> list(ParticipantsListOptions options) {
    java.util.Objects.requireNonNull(options);
    return new EcourierPaginator<>(
        (number, metadata) ->
            Fields.pageResponse(
                transport.request(
                    "GET", "/participants", RequestOptions.forPage(options.filters, number)),
                ParticipantData.class,
                ParticipantData::new,
                metadata));
  }

  /**
   * Retrieves the participant details.
   *
   * @param participant the eCourier identifier
   * @return the participant details
   */
  public ParticipantData find(String participant) {
    return Fields.response(get(participant), ParticipantData.class, ParticipantData::new);
  }

  /**
   * Retrieves the HTTP response for the details request.
   *
   * @param participant the eCourier identifier
   * @return the response with its original bytes
   */
  public HttpResponse<byte[]> get(String participant) {
    return transport.get("/participants/" + Transport.segment(participant));
  }

  /**
   * Creates a participant in eCourier and queues network registration. Check channel activation in
   * the eCourier portal. Standard signing requires the customer's completed signature first. For
   * custom signing, upload the signed PDF first. Intermediary teams can register participants
   * immediately after creating the company.
   *
   * @param participant the registration details
   * @return the newly created eCourier participant
   */
  public ParticipantData create(CreateParticipantData participant) {
    return submit(
        "POST", "/participants", RequestOptions.forModel("participant", participant.body()));
  }

  /**
   * Updates the participant's network registration.
   *
   * @param participant the eCourier identifier
   * @param data the changes to apply
   * @return the updated participant
   */
  public ParticipantData update(String participant, UpdateParticipantData data) {
    return submit(
        "PATCH",
        "/participants/" + Transport.segment(participant),
        RequestOptions.forModel("data", data.body()));
  }

  /**
   * Removes a registered participant.
   *
   * @param participant the eCourier identifier
   */
  public void delete(String participant) {
    transport.request(
        "DELETE",
        "/participants/" + Transport.segment(participant),
        RequestOptions.builder().build());
  }

  private ParticipantData submit(String method, String path, RequestOptions options) {
    return Fields.response(
        transport.request(method, path, options), ParticipantData.class, ParticipantData::new);
  }
}
