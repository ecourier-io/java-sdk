package io.ecourier.sdk;

import java.io.InputStream;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Submission, delivery tracking and rendering of business documents. */
public final class DocumentsResource {
  private final Transport transport;

  DocumentsResource(Transport transport) {
    this.transport = transport;
  }

  private static String path(String document) {
    return "/documents/" + Transport.segment(document);
  }

  /**
   * Lists matching records, fetching each page only as it is reached.
   *
   * @return a lazy paginator
   */
  public EcourierPaginator<DocumentListItemData> list() {
    return list(DocumentsListOptions.builder().build());
  }

  /**
   * Lists matching records, fetching each page only as it is reached.
   *
   * @param options filters and page size
   * @return a lazy paginator
   */
  public EcourierPaginator<DocumentListItemData> list(DocumentsListOptions options) {
    java.util.Objects.requireNonNull(options);
    return new EcourierPaginator<>(
        (number, metadata) ->
            Fields.pageResponse(
                transport.request(
                    "GET", "/documents", RequestOptions.forPage(options.filters, number)),
                DocumentListItemData.class,
                DocumentListItemData::new,
                metadata));
  }

  /**
   * Retrieves the document details.
   *
   * @param document the eCourier identifier
   * @return the document details
   */
  public DocumentData find(String document) {
    return Fields.response(get(document), DocumentData.class, DocumentData::new);
  }

  /**
   * Retrieves the HTTP response for the details request.
   *
   * @param document the eCourier identifier
   * @return the response with its original bytes
   */
  public HttpResponse<byte[]> get(String document) {
    return transport.get("/documents/" + Transport.segment(document));
  }

  /**
   * Submits a structured invoice or credit note.
   *
   * @param channel the delivery network
   * @param document the structured document
   * @return the assigned document identifier
   */
  public SendDocumentData sendJson(Channel channel, InvoiceDocumentData document) {
    return sendJson(channel, document, DocumentsSendJsonOptions.builder().build());
  }

  /**
   * Submits a structured invoice or credit note.
   *
   * @param channel the delivery network
   * @param document the structured document
   * @param options the idempotency settings
   * @return the assigned document identifier
   */
  public SendDocumentData sendJson(
      Channel channel, InvoiceDocumentData document, DocumentsSendJsonOptions options) {
    // Both top-level fields already have their public argument names.
    return send(
        "/documents/json",
        RequestOptions.forModel(
            "",
            Map.of("channel", channel.value(), "document", document.body()),
            submissionHeaders(options.idempotencyKey, options.idempotencyKeyTtl)));
  }

  /**
   * Submits the exact XML bytes to eCourier for asynchronous validation and delivery. Use the
   * returned document ID with {@link #find(String)} or follow the outcome through webhooks.
   *
   * @param xml the original XML bytes
   * @param channel the delivery network
   * @param senderScheme the sender identifier scheme
   * @param senderId the sender identifier
   * @param recipientScheme the recipient identifier scheme
   * @param recipientId the recipient identifier
   * @return the assigned document identifier
   */
  public SendDocumentData sendXml(
      byte[] xml,
      Channel channel,
      IdentifierScheme senderScheme,
      String senderId,
      IdentifierScheme recipientScheme,
      String recipientId) {
    return sendXml(
        xml,
        channel,
        senderScheme,
        senderId,
        recipientScheme,
        recipientId,
        DocumentsSendXmlOptions.builder().build());
  }

  /**
   * Submits the exact XML bytes to eCourier for asynchronous validation and delivery. Use the
   * returned document ID with {@link #find(String)} or follow the outcome through webhooks.
   *
   * @param xml the original XML bytes
   * @param channel the delivery network
   * @param senderScheme the sender identifier scheme
   * @param senderId the sender identifier
   * @param recipientScheme the recipient identifier scheme
   * @param recipientId the recipient identifier
   * @param options the idempotency settings
   * @return the assigned document identifier
   */
  public SendDocumentData sendXml(
      byte[] xml,
      Channel channel,
      IdentifierScheme senderScheme,
      String senderId,
      IdentifierScheme recipientScheme,
      String recipientId,
      DocumentsSendXmlOptions options) {
    var headers = submissionHeaders(options.idempotencyKey, options.idempotencyKeyTtl);
    headers.putAll(
        Map.of(
            "Content-Type",
            "application/xml",
            "Ecourier-Channel",
            channel.value(),
            "Ecourier-Sender-Scheme",
            senderScheme.value(),
            "Ecourier-Sender-Id",
            senderId,
            "Ecourier-Recipient-Scheme",
            recipientScheme.value(),
            "Ecourier-Recipient-Id",
            recipientId));
    return send("/documents/xml", RequestOptions.builder().headers(headers).body(xml).build());
  }

  private static Map<String, String> submissionHeaders(String key, Integer ttl) {
    var headers = new LinkedHashMap<String, String>();
    if (key != null) {
      headers.put("Idempotency-Key", key);
    }
    if (ttl != null) {
      headers.put("Idempotency-Key-TTL", ttl.toString());
    }
    return headers;
  }

  private SendDocumentData send(String path, RequestOptions options) {
    return Fields.response(
        transport.request("POST", path, options), SendDocumentData.class, SendDocumentData::new);
  }

  /**
   * Downloads the document as XML.
   *
   * @param document the eCourier document identifier
   * @return the original XML stream, which the caller closes
   */
  public InputStream contentAsXml(String document) {
    return transport.stream(path(document) + "/xml", RequestOptions.builder().build());
  }

  /**
   * Renders an invoice or credit note as HTML. This operation is experimental.
   *
   * @param document the eCourier document identifier
   * @return the content stream, which the caller closes
   * @throws GoneException if the XML is no longer stored (HTTP 410)
   * @throws ValidationException if the document type has no rendering, as for an XRechnung
   *     Extension document, or rendering fails (HTTP 422)
   */
  public InputStream renderAsHtml(String document) {
    return renderAsHtml(document, DocumentsRenderAsHtmlOptions.builder().build());
  }

  /**
   * Renders an invoice or credit note as HTML in the requested language. This operation is
   * experimental.
   *
   * @param document the eCourier document identifier
   * @param options rendering settings
   * @return the content stream, which the caller closes
   * @throws GoneException if the XML is no longer stored (HTTP 410)
   * @throws ValidationException if the document type has no rendering, as for an XRechnung
   *     Extension document, or rendering fails (HTTP 422)
   */
  public InputStream renderAsHtml(String document, DocumentsRenderAsHtmlOptions options) {
    var request = RequestOptions.builder();
    if (options.locale != null) {
      request.query(Map.of("locale", List.of(options.locale.value())));
    }
    return transport.stream(path(document) + "/html", request.build());
  }

  /**
   * Renders an invoice or credit note as PDF. This operation is experimental.
   *
   * @param document the eCourier document identifier
   * @return the content stream, which the caller closes
   * @throws GoneException if the XML is no longer stored (HTTP 410)
   * @throws ValidationException if the document type has no rendering, as for an XRechnung
   *     Extension document, or rendering fails (HTTP 422)
   */
  public InputStream renderAsPdf(String document) {
    return renderAsPdf(document, DocumentsRenderAsPdfOptions.builder().build());
  }

  /**
   * Renders an invoice or credit note as PDF in the requested language. This operation is
   * experimental.
   *
   * @param document the eCourier document identifier
   * @param options rendering settings
   * @return the content stream, which the caller closes
   * @throws GoneException if the XML is no longer stored (HTTP 410)
   * @throws ValidationException if the document type has no rendering, as for an XRechnung
   *     Extension document, or rendering fails (HTTP 422)
   */
  public InputStream renderAsPdf(String document, DocumentsRenderAsPdfOptions options) {
    var request = RequestOptions.builder();
    if (options.locale != null) {
      request.query(Map.of("locale", List.of(options.locale.value())));
    }
    return transport.stream(path(document) + "/pdf", request.build());
  }

  /**
   * Marks a received document as Delivered. Its current status must be Ready or Delivered.
   *
   * @param document the eCourier document identifier
   * @return the updated document
   */
  public DocumentData markDelivered(String document) {
    return markDelivered(document, DocumentsMarkDeliveredOptions.builder().build());
  }

  /**
   * Changes a received document in Ready or Delivered status. Setting delivered to true marks it
   * Delivered. Setting it to false returns it to Ready.
   *
   * @param document the eCourier document identifier
   * @param options the delivery acknowledgement
   * @return the updated document
   */
  public DocumentData markDelivered(String document, DocumentsMarkDeliveredOptions options) {
    return Fields.response(
        transport.request(
            "PATCH",
            path(document) + "/delivered",
            RequestOptions.builder().json(Map.of("delivered", options.delivered)).build()),
        DocumentData.class,
        DocumentData::new);
  }
}
