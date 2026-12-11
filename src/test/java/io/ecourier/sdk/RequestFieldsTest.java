package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RequestFieldsTest {
  @ParameterizedTest
  @ValueSource(strings = {"pdf", "signer", "signer.firstName", "signer.lastName", "signer.title"})
  void identifiesTheNullUploadPartBeforeSending(String field) throws Exception {
    var signer =
        CompanyAuthorisationSignerData.builder()
            .firstName(field.equals("signer.firstName") ? null : "Robin")
            .lastName(field.equals("signer.lastName") ? null : "Lind")
            .title(field.equals("signer.title") ? null : "Director")
            .build();
    var data =
        SubmitAuthorisationPdfData.builder()
            .pdf(field.equals("pdf") ? null : new byte[] {1})
            .signer(field.equals("signer") ? null : signer)
            .build();
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var companies = api.client().companies();
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> companies.submitAuthorisationPdf("registration", data));
      assertEquals(field + " must have a value for a PDF upload", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"firstName", "lastName", "title"})
  void rejectsMalformedSignerTextBeforeUpload(String field) throws Exception {
    String malformed = "Private\uD800";
    var signer =
        CompanyAuthorisationSignerData.builder()
            .firstName(field.equals("firstName") ? malformed : "René")
            .lastName(field.equals("lastName") ? malformed : "Lind")
            .title(field.equals("title") ? malformed : "Director")
            .build();
    var data = SubmitAuthorisationPdfData.builder().pdf(new byte[] {1}).signer(signer).build();
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var companies = api.client().companies();
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> companies.submitAuthorisationPdf("registration", data));
      assertEquals(
          "data.signer." + field + " must contain well-formed Unicode", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"firstName", "lastName", "title"})
  void rejectsMalformedSignerTextBeforeCompanyCreation(String field) throws Exception {
    String malformed = "Private\uD800";
    var signer =
        CompanyAuthorisationSignerData.builder()
            .firstName(field.equals("firstName") ? malformed : "René")
            .lastName(field.equals("lastName") ? malformed : "Lind")
            .title(field.equals("title") ? malformed : "Director")
            .build();
    var data =
        CreateCompanyData.builder()
            .name("Lind")
            .country("DK")
            .companyNo("130")
            .signer(signer)
            .build();
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var companies = api.client().companies();
      var error = assertThrows(IllegalArgumentException.class, () -> companies.create(data));
      assertEquals(
          "company.signer." + field + " must contain well-formed Unicode", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  @Test
  void namesMalformedInvoiceTextByItsPathBeforeSending() throws Exception {
    var line =
        InvoiceLineData.builder().id("1").name("Service").sellersItemId("Private\uDC00").build();
    var invoice =
        InvoiceDocumentData.builder()
            .type(InvoiceDocumentType.INVOICE)
            .id("A-14")
            .issueDate(java.time.LocalDate.of(2026, 3, 16))
            .currency(Currency.DKK)
            .supplier(null)
            .customer(null)
            .lines(List.of(line))
            .totals(null)
            .build();
    var calls = new AtomicInteger();
    try (var api =
        new LocalApi(
            exchange -> {
              calls.incrementAndGet();
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var documents = api.client().documents();
      var error =
          assertThrows(
              IllegalArgumentException.class, () -> documents.sendJson(Channel.PEPPOL, invoice));
      assertEquals(
          "document.lines[0].sellersItemId must contain well-formed Unicode", error.getMessage());
      assertEquals(0, calls.get());
    }
  }

  private static final String UNUSUAL_FIRST_NAME = "A\uD842\uDFB7";
  private static final String UNUSUAL_LAST_NAME = "Dahl\uFFFD";

  private static CompanyAuthorisationSignerData unusualSigner() {
    return CompanyAuthorisationSignerData.builder()
        .firstName(UNUSUAL_FIRST_NAME)
        .lastName(UNUSUAL_LAST_NAME)
        .title("Direktør")
        .build();
  }

  @Test
  void jsonKeepsSupplementaryAndReplacementCharactersInSignerText() throws Exception {
    var data =
        CreateCompanyData.builder()
            .name("Lind")
            .country("DK")
            .companyNo("130")
            .signer(unusualSigner())
            .build();
    var body = new AtomicReference<byte[]>();
    try (var api =
        new LocalApi(
            exchange -> {
              body.set(exchange.getRequestBody().readAllBytes());
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var client = api.client();
      assertThrows(ValidationException.class, () -> client.companies().create(data));
      var signer = FixtureData.JSON.readTree(body.get()).required("signer");
      assertEquals(UNUSUAL_FIRST_NAME, signer.required("first_name").textValue());
      assertEquals(UNUSUAL_LAST_NAME, signer.required("last_name").textValue());
      assertEquals("Direktør", signer.required("title").textValue());
    }
  }

  @Test
  void multipartKeepsSupplementaryAndReplacementCharactersInSignerText() throws Exception {
    var data =
        SubmitAuthorisationPdfData.builder().pdf(new byte[] {1}).signer(unusualSigner()).build();
    var body = new AtomicReference<byte[]>();
    try (var api =
        new LocalApi(
            exchange -> {
              body.set(exchange.getRequestBody().readAllBytes());
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var client = api.client();
      assertThrows(
          ValidationException.class,
          () -> client.companies().submitAuthorisationPdf("registration", data));
      String form = new String(body.get(), StandardCharsets.UTF_8);
      assertTrue(
          form.contains("name=\"signer[first_name]\"\r\n\r\n" + UNUSUAL_FIRST_NAME + "\r\n"));
      assertTrue(form.contains("name=\"signer[last_name]\"\r\n\r\n" + UNUSUAL_LAST_NAME + "\r\n"));
      assertTrue(form.contains("name=\"signer[title]\"\r\n\r\nDirektør\r\n"));
    }
  }

  @Test
  void reportsMissingRequiredFieldsInDeclarationOrder() {
    var builder = CreateParticipantData.builder();
    assertEquals(
        "Missing field company_id",
        assertThrows(IllegalArgumentException.class, builder::build).getMessage());
    builder.companyId("company");
    assertEquals(
        "Missing field scheme",
        assertThrows(IllegalArgumentException.class, builder::build).getMessage());
  }

  @Test
  void keepsExplicitNullAndOmissionDistinctAcrossBuilderReuse() throws Exception {
    var builder =
        CreateParticipantData.builder()
            .companyId(null)
            .scheme(IdentifierScheme.GLN)
            .channels(java.util.List.of(Channel.PEPPOL));
    var omitted = builder.build();
    var explicit = builder.identifier(null).build();
    var expected = FixtureData.JSON.createObjectNode();
    expected.putNull("company_id").put("scheme", "GLN").putArray("channels").add("Peppol");
    sends(expected, client -> client.participants().create(omitted));
    expected.putNull("identifier");
    sends(expected, client -> client.participants().create(explicit));
  }

  private static void sends(JsonNode expected, Consumer<EcourierClient> action) throws Exception {
    var observed = new AtomicReference<JsonNode>();
    try (var api =
        new LocalApi(
            exchange -> {
              observed.set(FixtureData.JSON.readTree(exchange.getRequestBody()));
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var client = api.client();
      assertThrows(ValidationException.class, () -> action.accept(client));
      assertEquals(expected, observed.get());
    }
  }

  private static final String SIGNER =
      "{\"first_name\":\"Robin\",\"last_name\":\"Lind\",\"title\":\"Director\"}";

  @Test
  void writesEveryCompanyCreationField() throws Exception {
    var data =
        FixtureData.JSON.readTree(
            "{\"name\":\"Lind\",\"country\":\"DK\",\"company_no\":\"130\",\"signer\":"
                + SIGNER
                + ",\"redirect_url\":\"https://example.org/signed\"}");
    var company =
        CreateCompanyData.class.cast(
            new Arguments(null).builder(CreateCompanyData.class, data, "company"));
    sends(data, client -> client.companies().create(company));
  }

  @Test
  void writesEveryCompanyUpdateField() throws Exception {
    var data = UpdateCompanyData.builder().name("Revised").build();
    sends(
        FixtureData.JSON.readTree("{\"name\":\"Revised\"}"),
        client -> client.companies().update("registration", data));
  }

  @Test
  void writesEveryParticipantCreationField() throws Exception {
    var data =
        FixtureData.JSON.readTree(
            "{\"company_id\":\"store\",\"scheme\":\"GLN\",\"identifier\":\"1\","
                + "\"channels\":[\"Peppol\"],\"capability_set_id\":\"orders\"}");
    var registration =
        CreateParticipantData.class.cast(
            new Arguments(null).builder(CreateParticipantData.class, data, "participant"));
    sends(data, client -> client.participants().create(registration));
  }

  @Test
  void writesEveryParticipantUpdateField() throws Exception {
    var data =
        FixtureData.JSON.readTree(
            "{\"capability_set_id\":\"custom\",\"channels\":[\"NemHandel\"]}");
    var changes =
        UpdateParticipantData.class.cast(
            new Arguments(null).builder(UpdateParticipantData.class, data, "data"));
    sends(data, client -> client.participants().update("registration", changes));
  }

  @Test
  void writesEveryAgreementField() throws Exception {
    byte[] pdf = {37, 80, 68, 70, 0, -1};
    var signer =
        CompanyAuthorisationSignerData.builder()
            .firstName("René")
            .lastName("Lind")
            .title("Director")
            .build();
    var data = SubmitAuthorisationPdfData.builder().signer(signer).pdf(pdf).build();
    var body = new AtomicReference<byte[]>();
    try (var api =
        new LocalApi(
            exchange -> {
              body.set(exchange.getRequestBody().readAllBytes());
              LocalApi.reply(exchange, 422, "{}");
            })) {
      var client = api.client();
      assertThrows(
          ValidationException.class,
          () -> client.companies().submitAuthorisationPdf("registration", data));
      String form = new String(body.get(), StandardCharsets.UTF_8);
      assertTrue(form.contains("name=\"pdf\""));
      assertTrue(
          new String(body.get(), StandardCharsets.ISO_8859_1)
              .contains(new String(pdf, StandardCharsets.ISO_8859_1)));
      assertTrue(form.contains("name=\"signer[first_name]\"\r\n\r\nRené\r\n"));
      assertTrue(form.contains("name=\"signer[last_name]\"\r\n\r\nLind\r\n"));
      assertTrue(form.contains("name=\"signer[title]\"\r\n\r\nDirector\r\n"));
    }
  }

  @Test
  void writesEveryInvoiceAndNestedField() throws Exception {
    var invoice =
        FixtureData.JSON.readTree(
            """
 {"type":"Invoice","id":"A-14","uuid":"00442000-0000-0000-0000-000000000001",
 "issue_date":"2026-03-16","due_date":"2026-04-15",
 "invoice_document_references":[{"id":"previous","issue_date":"2026-03-01"}],
 "order_reference":"PO-1","currency":"DKK","supplier":{},"customer":{},
 "lines":[{"id":"one","name":"Service","description":"Subscription","quantity":"1.0",
 "unit_code":"MON","unit_price":"100.00","line_total":"100.00","item_id":"12345678",
 "sellers_item_id":"Service-1","buyers_item_id":"Subscription-1","tax_category":{
 "code":"S","percent":"25","exemption_reason":"example","tax_amount":"25.00"}}],
 "payment":{"payment_terms_note":"Thirty days","payment_means":[{"id":1,"code":"30",
 "account":{"id":"account","scheme":"IBAN","bank_id":"bank","bank_name":"Local bank"},
 "remittance_text":"A-14"}]},
 "totals":{"subtotal_amount":"100.00","tax_amount":"25.00","total_amount":"125.00"}}
 """);
    var party =
        FixtureData.JSON.readTree(
            """
 {"participant":{"scheme":"GLN","id":"participant"},"name":"Lind",
 "simplified_address":{"street_name":"Harbour Road","city":"Aarhus",
 "postal_code":"8000","country":"DK"},
 "registration_number":"130","vat_id":"DK130",
 "contact":{"name":"Robin","email":"a@example.org","phone":"123"}}
 """);
    var object = invoice.require();
    if (!(object instanceof com.fasterxml.jackson.databind.node.ObjectNode document)) {
      throw new AssertionError();
    }
    document.set("supplier", party);
    document.set("customer", party);
    var payload =
        InvoiceDocumentData.class.cast(
            new Arguments(null).builder(InvoiceDocumentData.class, document, "document"));
    var expected = FixtureData.JSON.createObjectNode();
    expected.put("channel", "Peppol");
    expected.set("document", document);
    sends(expected, client -> client.documents().sendJson(Channel.PEPPOL, payload));
  }
}
