# eCourier Java SDK

Send and receive business documents through eCourier on Peppol and NemHandel. The SDK requires Java 17 or later. Each client uses the JDK HTTP client and can serve multiple threads. Read each download stream from one thread at a time and close it after use.

## Installation

Add the Maven Central artifact to a Gradle project, replacing VERSION with the version of the release.

```groovy
repositories { mavenCentral() }
dependencies { implementation 'io.ecourier:ecourier:VERSION' }
```

All public types are in `io.ecourier.sdk`. The API key selects the workspace and its test or live mode. Keep it on your server. These examples use the following imports.

```java
import io.ecourier.sdk.*;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
```

## Client and requests

```java
static EcourierClient connect(String apiKey) {
    return new EcourierClient(apiKey);
}

static EcourierClient connect(String apiKey, String baseUrl) {
    var options = EcourierClientOptions.builder()
        .baseUrl(baseUrl)
        .connectTimeout(Duration.ofSeconds(10))
        .requestTimeout(Duration.ofSeconds(100))
        .build();
    return new EcourierClient(apiKey, options);
}

static HttpResponse<byte[]> request(EcourierClient client, String endpoint) {
    return client.request("GET", endpoint);
}

static HttpResponse<byte[]> search(EcourierClient client, String endpoint) {
    var options = RequestOptions.builder()
        .query(Map.of("language", List.of("en")))
        .headers(Map.of("Accept", "application/json"))
        .json(Map.of("reference", "INV-120"))
        .build();
    return client.request("POST", endpoint, options);
}
```

The default base URL is `https://api.ecourier.io/v1`. Both timeouts are positive Java durations. Use HTTP only for local loopback servers. The client refuses redirects. The JDK HTTP client can repeat a GET if the connection closes before a response arrives.

Use `body(byte[])` for a raw body. Calling `json(null)` sends JSON null. An uncalled setter omits the body. Raw requests and the resources' `get` methods return the original HTTP response with its bytes.

`json(...)` checks that string values and object keys contain well-formed Unicode. An unpaired surrogate raises `IllegalArgumentException` before sending. The message identifies the value, such as `json.lines[0].description`, or the containing object if a key is malformed.

## Companies and pagination

A list makes its first request when you start iterating. Each iterator fetches another page only as needed. Use `page(number)` for direct access to one page and its totals.

```java
static void browseCompanies(EcourierClient client) {
    for (CompanyListItemData company : client.companies().list()) {
        System.out.println(company.getName());
    }
    var options = CompaniesListOptions.builder()
        .country(List.of("DK")).perPage(25).build();
    var companies = client.companies().list(options);
    Page<CompanyListItemData> page = companies.page(2);
    System.out.println(page.getCurrentPage() + " / " + page.getLastPage());
    for (var company : companies.items()) {
        System.out.println(company.getCompanyNo());
    }
}

static CompanyData registerCompany(EcourierClient client) {
    var signer = CompanyAuthorisationSignerData.builder()
        .firstName("Robin").lastName("Lind").title("Director").build();
    var company = CreateCompanyData.builder()
        .name("Lind Services").country("DK").companyNo("12345678")
        .signer(signer).build();
    return client.companies().create(company);
}

static String standardSigningUrl(CompanyData company) {
    return company.getAuthorisation().flatMap(CompanyAuthorisationData::getSignUrl)
        .orElseThrow(() -> new IllegalStateException("No outstanding signing URL"));
}

static boolean standardAgreementSigned(EcourierClient client, String companyId) {
    return client.companies().find(companyId).getAuthorisation()
        .map(CompanyAuthorisationData::getSigned).orElse(false);
}

static CompanyData renameCompany(EcourierClient client, String id, String name) {
    return client.companies().update(id, UpdateCompanyData.builder().name(name).build());
}

static CompanyData agreement(EcourierClient client, String id, byte[] pdf,
                             CompanyAuthorisationSignerData signer) {
    var data = SubmitAuthorisationPdfData.builder().pdf(pdf).signer(signer).build();
    return client.companies().submitAuthorisationPdf(id, data);
}

static void inspectCompany(EcourierClient client, String id) {
    CompanyData company = client.companies().find(id);
    HttpResponse<byte[]> original = client.companies().get(id);
    System.out.println(company.getWebUrl());
    System.out.println(original.statusCode());
}

static void deleteCompany(EcourierClient client, String id) {
    client.companies().delete(id);
}
```

Your team’s signing flow determines when you can register the company’s first participant.

- **Standard signing.** Supply the signer when creating the company. Direct the customer to the URL returned by `standardSigningUrl(company)`. After the customer signs, refresh the company with `standardAgreementSigned(client, company.getId())`. Register participants when it returns true. An earlier registration request receives HTTP 422.
- **Custom signing.** Signer details are optional at company creation. Upload the signed PDF and signer details with `submitAuthorisationPdf`. A successful upload allows participant registration while staff review is pending.
- **Intermediary.** Signer details are optional at creation. Participant registration can begin as soon as the company exists.

## Participants and lookup

Creating a participant queues registration on its configured channels. Check each channel’s activation status in the eCourier portal.

Omit a builder setter to leave its field out of the request. Call a nullable setter with null to send JSON null. For a participant update, this lets you leave the capability set unchanged or reset it to the default.

Text in a data object reaches the API unchanged. It must be well-formed Unicode. A string with an unpaired surrogate raises `IllegalArgumentException` before the request is sent. The message names the field starting from the method argument, such as `company.signer.firstName` for `companies().create(company)`.

```java
static ParticipantData registerParticipant(EcourierClient client, String companyId) {
    var data = CreateParticipantData.builder().companyId(companyId)
        .scheme(IdentifierScheme.GLN).channels(List.of(Channel.PEPPOL)).build();
    return client.participants().create(data);
}

static ParticipantData resetCapabilities(EcourierClient client, String id) {
    return client.participants().update(id,
        UpdateParticipantData.builder().capabilitySetId(null).build());
}

static void browseParticipants(EcourierClient client, String id) {
    var all = client.participants().list();
    var filtered = client.participants().list(
        ParticipantsListOptions.builder().scheme(List.of(IdentifierScheme.GLN)).build());
    ParticipantData participant = client.participants().find(id);
    HttpResponse<byte[]> raw = client.participants().get(id);
    System.out.println(participant.getFullIdentifier());
}

static void deregisterParticipant(EcourierClient client, String id) {
    client.participants().delete(id);
}

static void lookUp(EcourierClient client, String gln) {
    ParticipantLookupData entry =
        client.lookup().findParticipant(Channel.PEPPOL, IdentifierScheme.GLN, gln);
    HttpResponse<byte[]> raw = client.lookup().get(Channel.PEPPOL, IdentifierScheme.GLN, gln);
    System.out.println(entry.getEntityName().orElse("No business card"));
    for (ParticipantLookupContactData contact : entry.getContacts()) {
        contact.getEmail().ifPresent(System.out::println);
    }
    for (ParticipantLookupDocumentTypeData documentType : entry.getDocumentTypes()) {
        System.out.println(documentType.getType().value());
        for (ParticipantLookupProfileData profile : documentType.getProfiles()) {
            if (profile.getSupported()) {
                System.out.println(profile.getName().orElse(profile.getId()));
            }
        }
    }
}
```

A lookup raises `NotFoundException` when the participant is not registered on the network. A participant can be registered without a business card in the network's directory. Its name, country, registration date and organisation number are then empty, and it has no websites or contacts. Its document types still list what it can receive. The organisation number is also empty when the business card has none, which is usual on Peppol.

Each document type lists the profiles the participant accepts it with. `getSupported()` tells whether eCourier can send and receive documents with a profile. The business card also gives `getGeoInfo()`, `getAdditionalInfo()` and `getWebsites()`.

## Documents

Filter the list by `type`, `ublId` or `ublUuid`. Each accepts multiple values.
Spaces, commas and leading zeroes are part of an identifier. Each list item exposes
`getUbl().getId()` and `getUbl().getUuid()` when available. The creation window includes `createdFrom`
and excludes `createdTo`. Use `Instant` values for both bounds.
The SDK converts the bounds to UTC. The API accepts up to six fractional digits.

Use `DocumentsSendJsonOptions` or `DocumentsSendXmlOptions` to supply the send options.
For JSON and XML sends, set `idempotencyKey` to identify one submission.
If the outcome is uncertain, repeat the same request with the same key in the same team
and mode before expiry to get the original document ID. A different request with that
key returns HTTP 422 (`Api.IdempotencyConflict`). Quote keys containing commas.
The default lifetime is 24 hours. Set `idempotencyKeyTtl` in seconds (86400 to 2592000).
The SDK does not retry automatically. A send without a key or after expiry can create a duplicate.

Use XML to submit an existing document byte for byte. The returned document ID confirms acceptance for processing. Validation and delivery happen asynchronously. Follow the outcome with `client.documents().find(id)` or document webhooks. For a structured invoice or credit note, use the data builders. Supply decimal amounts as strings to preserve their precision.

```java
static SendDocumentData sendXml(EcourierClient client, byte[] xml, String from, String to) {
    return client.documents().sendXml(xml, Channel.PEPPOL,
        IdentifierScheme.GLN, from, IdentifierScheme.GLN, to);
}

static SendDocumentData invoice(EcourierClient client, InvoicePartyData supplier,
                                InvoicePartyData customer, InvoiceLineData line) {
    var document = InvoiceDocumentData.builder().type(InvoiceDocumentType.INVOICE)
        .id("INV-120").issueDate(LocalDate.of(2026, 12, 1)).currency(Currency.DKK)
        .supplier(supplier).customer(customer).lines(List.of(line))
        .totals(InvoiceTotalsData.builder().subtotalAmount("100.00")
            .taxAmount("25.00").totalAmount("125.00").build()).build();
    return client.documents().sendJson(Channel.PEPPOL, document);
}
```

On NemHandel, eCourier writes the UUID to the document XML and returns it as `ubl.uuid`. If you omit it, eCourier generates one. Peppol ignores this field. If you’re unsure whether a submission succeeded, resending it with the same UUID can deliver the invoice twice.

```java
static void inspectDocuments(EcourierClient client, String id) {
    var all = client.documents().list();
    var pending = client.documents().list(
        DocumentsListOptions.builder().status(List.of(DocumentStatus.PENDING)).build());
    DocumentData document = client.documents().find(id);
    HttpResponse<byte[]> raw = client.documents().get(id);
    System.out.println(document.getStatus().value());
}

static void download(EcourierClient client, String id, java.io.OutputStream destination)
        throws java.io.IOException {
    try (InputStream xml = client.documents().contentAsXml(id)) {
        xml.transferTo(destination);
    }
}

static InputStream html(EcourierClient client, String id, boolean danish) {
    return danish ? client.documents().renderAsHtml(id,
        DocumentsRenderAsHtmlOptions.builder().locale(Locale.DA).build())
        : client.documents().renderAsHtml(id);
}

static InputStream pdf(EcourierClient client, String id, boolean danish) {
    return danish ? client.documents().renderAsPdf(id,
        DocumentsRenderAsPdfOptions.builder().locale(Locale.DA).build())
        : client.documents().renderAsPdf(id);
}

static DocumentData acknowledge(EcourierClient client, String id, boolean delivered) {
    return delivered ? client.documents().markDelivered(id)
        : client.documents().markDelivered(id,
            DocumentsMarkDeliveredOptions.builder().delivered(false).build());
}
```

HTML and PDF rendering are experimental. Only invoices and credit notes have a rendering, and XRechnung Extension documents have none. Both methods raise `GoneException` (HTTP 410) when the XML is no longer stored, and `ValidationException` (HTTP 422) when the document type has no rendering or the document cannot be rendered.

Only received documents in Ready or Delivered status can be acknowledged. The default `markDelivered(id)` sets the status to Delivered. Passing `delivered(false)` returns it to Ready.

The caller closes the streams returned by the rendering methods. The request timeout does not cut off a download that keeps arriving. A read throws `java.net.http.HttpTimeoutException` when no bytes arrive for as long as the request timeout. An unknown status or other open enum value retains its wire text. Read it with `value()` or compare it with `DocumentStatus.of("Pending")` using `equals`. Printing the value gives the same text. A data object prints its type and its fields, such as `SendDocumentData{id=...}`, so a logged invoice shows what the invoice holds. Returned lists are immutable.

## Errors

| HTTP status | Exception |
| --- | --- |
| 400 | BadRequestException |
| 401 | AuthenticationException |
| 402 | PaymentRequiredException |
| 403 | ForbiddenException |
| 404 | NotFoundException |
| 410 | GoneException |
| 422 | ValidationException |
| 424 | FailedDependencyException |
| 429 | RateLimitExceededException |
| Other unsuccessful status | EcourierException |

```java
static void updateName(EcourierClient client, String id, String name) {
    try {
        renameCompany(client, id, name);
    } catch (ValidationException error) {
        if (error.getErrors().containsKey("name")) {
            System.out.println("Check the company name.");
        } else {
            throw error;
        }
    } catch (EcourierException error) {
        System.out.println(error.getStatus());
        error.getErrorCode().ifPresent(System.out::println);
    }
}
```

Read the server message with `getMessage()`. Treat it and the original response bytes as customer data. `getResponse()` gives the original HTTP response with its bytes. Java object serialization is unsupported for exceptions that carry it.

### Rate limits

The API limits how many requests a team can make in a minute. Above the limit it answers with HTTP 429, which raises `RateLimitExceededException` with the error code `Api.RateLimitExceeded`. The SDK does not send the request again.

```java
static void findLater(EcourierClient client, String id) throws InterruptedException {
    try {
        client.documents().find(id);
    } catch (RateLimitExceededException error) {
        int seconds = error.getRetryAfter().orElse(60);
        error.getLimit().ifPresent(System.out::println);
        error.getRemaining().ifPresent(System.out::println);
        error.getResetsAt().ifPresent(System.out::println);
        Thread.sleep(Duration.ofSeconds(seconds).toMillis());
    }
}
```

`getRetryAfter()` is the number of seconds to wait before trying again. `getLimit()` is the number of requests allowed in a minute, `getRemaining()` the number left in the current minute, and `getResetsAt()` the instant the limit resets. Each getter is empty if its header is missing, contains anything other than digits, or exceeds the range of its `Integer` or `Instant`. The other getters are read independently. Use `error.getResponse().headers()` to read the original header text.

### Failures without an error response

Two kinds of failure are not an `EcourierException`, because the API did not answer with an error.

| Exception | When |
| --- | --- |
| NetworkException | No response arrived, such as a failed connection or a timeout. It has the underlying failure as its cause. |
| UnexpectedResponseException | The request succeeded, and the response is not what this version of the SDK can read. |

`UnexpectedResponseException` is raised as it is when the body is not JSON or not a JSON object. Two exceptions extend it and name the model and the wire field with `getDataClass()` and `getField()`. `MissingResponseFieldException` is for a required field that is missing. `InvalidResponseFieldException` is for a value its field cannot hold, such as a number in place of text. All three keep the HTTP response.

```java
static void findSafely(EcourierClient client, String id) {
    try {
        client.documents().find(id);
    } catch (EcourierException error) {
        System.out.println(error.getStatus());
    } catch (NetworkException error) {
        System.out.println("No answer from the API");
    } catch (MissingResponseFieldException error) {
        System.out.println(error.getDataClass() + " lacks " + error.getField());
    } catch (InvalidResponseFieldException error) {
        System.out.println(error.getDataClass() + " cannot hold " + error.getField());
    } catch (UnexpectedResponseException error) {
        System.out.println(error.getResponse().statusCode());
    }
}
```

## Webhooks

Verify the signature over the exact request bytes **before parsing**. Deduplicate deliveries by `getEventId()` in durable storage. Once a verified event is durably queued, respond with 2xx quickly and process it separately. Older document events can lack a field introduced since the event was recorded.

```java
static void receive(byte[] body, String signature, String secret,
                    java.util.function.BiConsumer<String, WebhookEvent> enqueueOnce) {
    if (!WebhookSignature.verify(body, signature, secret)) {
        throw new IllegalArgumentException("Invalid webhook signature");
    }
    WebhookEvent event = WebhookEventFactory.fromRequestBody(body);
    enqueueOnce.accept(event.getEventId(), event);
}

static void process(WebhookEvent event) {
    if (event instanceof DocumentWebhook known) {
        System.out.println(known.getDocument().getId());
    } else if (event instanceof UnknownWebhook unknown) {
        System.out.println(unknown.getEventName());
    }
}
```
