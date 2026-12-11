package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** Queries a network directory for participant details. */
public final class LookupResource {
  private final Transport transport;

  LookupResource(Transport transport) {
    this.transport = transport;
  }

  /**
   * Looks up a participant by channel, scheme and identifier. The result has its business card from
   * the network's directory, and the document types and profiles it can receive. A participant can
   * be registered on the network without a business card. The business card fields are then empty.
   *
   * @param channel the network to search
   * @param scheme the identifier scheme
   * @param participantId the identifier within the scheme
   * @return the participant as found on the network
   * @throws NotFoundException if the participant is not registered on the network (HTTP 404)
   * @throws FailedDependencyException if the network's lookup service could not be reached, or gave
   *     an invalid answer (HTTP 424)
   */
  public ParticipantLookupData findParticipant(
      Channel channel, IdentifierScheme scheme, String participantId) {
    return Fields.response(
        get(channel, scheme, participantId),
        ParticipantLookupData.class,
        ParticipantLookupData::new);
  }

  /**
   * Retrieves the HTTP response for the directory lookup.
   *
   * @param channel the network to search
   * @param scheme the identifier scheme
   * @param participantId the identifier within the scheme
   * @return the response including its original body
   * @throws NotFoundException if the participant is not registered on the network (HTTP 404)
   * @throws FailedDependencyException if the network's lookup service could not be reached, or gave
   *     an invalid answer (HTTP 424)
   */
  public HttpResponse<byte[]> get(Channel channel, IdentifierScheme scheme, String participantId) {
    return transport.get(
        "/lookup/participants/"
            + Transport.segment(channel.value())
            + "/"
            + Transport.segment(scheme.value())
            + "/"
            + Transport.segment(participantId));
  }
}
