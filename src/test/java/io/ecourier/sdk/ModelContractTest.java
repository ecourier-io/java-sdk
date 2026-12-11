package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ModelContractTest {
  static List<Class<?>> models() throws IOException {
    var models = new ArrayList<Class<?>>();
    for (String folder : List.of("companies", "documents", "lookup", "participants")) {
      models.addAll(SourceTypes.in(folder));
    }
    return models;
  }

  @ParameterizedTest
  @MethodSource("models")
  void printsEveryField(Class<?> model) throws Exception {
    String text = empty(model).toString();
    assertTrue(text.startsWith(model.getSimpleName() + "{"), text);
    for (Method getter : model.getDeclaredMethods()) {
      if (Modifier.isPublic(getter.getModifiers()) && getter.getName().startsWith("get")) {
        String name = getter.getName();
        String field = Character.toLowerCase(name.charAt(3)) + name.substring(4);
        assertTrue(text.contains("{" + field + "=") || text.contains(", " + field + "="), field);
      }
    }
  }

  private static Object empty(Class<?> model) throws Exception {
    Method builder;
    try {
      builder = model.getMethod("builder");
    } catch (NoSuchMethodException ex) {
      // A response model is read from JSON. A primitive field needs a value.
      var fields = Fields.event(Map.of("signed", false, "supported", false), model.getSimpleName());
      return model.getDeclaredConstructor(Fields.class).newInstance(fields);
    }
    Object request = builder.invoke(null);
    for (Method setter : request.getClass().getDeclaredMethods()) {
      if (Modifier.isPublic(setter.getModifiers()) && setter.getParameterCount() == 1) {
        setter.invoke(request, (Object) null);
      }
    }
    return request.getClass().getMethod("build").invoke(request);
  }

  @Test
  void printsFieldsByTheirGetterNames() {
    var contact = InvoiceContactData.builder().name("Ada Berg").phone("70 20 30 40").build();
    assertEquals(
        "InvoiceContactData{name=Ada Berg, email=null, phone=70 20 30 40}", contact.toString());
  }

  @Test
  void printsAnAbsentOptionalFieldAsNull() {
    var issue =
        new DocumentValidationIssueData(
            Fields.event(Map.of("message", "No total"), "DocumentValidationIssueData"));
    assertEquals(
        "DocumentValidationIssueData{code=null, message=No total, location=null}",
        issue.toString());
  }

  @Test
  void printsTheSizeOfAnUploadAndNotItsBytes() {
    var signer =
        CompanyAuthorisationSignerData.builder()
            .firstName("Ada")
            .lastName("Berg")
            .title("CFO")
            .build();
    var upload =
        SubmitAuthorisationPdfData.builder()
            .pdf(new byte[] {37, 80, 68, 70})
            .signer(signer)
            .build();
    assertEquals(
        "SubmitAuthorisationPdfData{pdf=4 bytes, signer="
            + "CompanyAuthorisationSignerData{firstName=Ada, lastName=Berg, title=CFO}}",
        upload.toString());
  }
}
