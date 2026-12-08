package io.ecourier.sdk;

import java.net.http.HttpResponse;

/** Queries a network directory for participant details. */
public final class LookupResource {
  private final Transport transport;

  LookupResource(Transport transport) {
    this.transport = transport;
  }

  /**
   * Looks up a participant in a network registry.
   *
   * @param channel the network to search
   * @param scheme the identifier scheme
   * @param participantId the identifier within the scheme
   * @return the directory registration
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
