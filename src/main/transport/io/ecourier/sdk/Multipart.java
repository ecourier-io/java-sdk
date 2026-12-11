package io.ecourier.sdk;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

final class Multipart {
  private final String boundary = UUID.randomUUID().toString();
  private final ByteArrayOutputStream stream = new ByteArrayOutputStream();

  private Multipart() {}

  static RequestOptions agreement(SubmitAuthorisationPdfData data) {
    var form = new Multipart();
    form.line("--" + form.boundary);
    form.line("Content-Disposition: form-data; name=\"pdf\"; filename=\"authorisation.pdf\"");
    form.line("Content-Type: application/pdf");
    form.line("");
    form.stream.writeBytes(required(data.getPdf(), "pdf"));
    form.line("");
    var signer = required(data.getSigner(), "signer");
    form.field("signer[first_name]", signer.getFirstName(), "signer.firstName");
    form.field("signer[last_name]", signer.getLastName(), "signer.lastName");
    form.field("signer[title]", signer.getTitle(), "signer.title");
    form.line("--" + form.boundary + "--");
    return RequestOptions.builder()
        .headers(Map.of("Content-Type", "multipart/form-data; boundary=" + form.boundary))
        .body(form.stream.toByteArray())
        .build();
  }

  private static <T> T required(T value, String field) {
    if (value == null) {
      throw new IllegalArgumentException(field + " must have a value for a PDF upload");
    }
    return value;
  }

  private void field(String name, String value, String argument) {
    Transport.requireUnicode(required(value, argument), "data." + argument);
    line("--" + boundary);
    line("Content-Disposition: form-data; name=\"" + name + "\"");
    line("");
    line(value);
  }

  private void line(String line) {
    stream.writeBytes((line + "\r\n").getBytes(StandardCharsets.UTF_8));
  }
}
