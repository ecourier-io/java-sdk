package io.ecourier.sdk;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** References an earlier invoice. */
public final class InvoiceDocumentReferenceData {
  private static final List<String> REQUIRED_FIELDS = List.of("id");
  private final OptionalFields optionalFields;
  private final String id;
  private final LocalDate issueDate;

  private InvoiceDocumentReferenceData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.id = builder.id;
    this.issueDate = builder.issueDate;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the referenced invoice number, up to 100 characters} */
  public String getId() {
    return id;
  }

  /** {@return the issue date of the referenced invoice} */
  public Optional<LocalDate> getIssueDate() {
    return Optional.ofNullable(issueDate);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("id", id);
    optionalFields.put(result, "issue_date", issueDate == null ? null : issueDate.toString());
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceDocumentReferenceData{id=" + id + ", issueDate=" + issueDate + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String id;
    private LocalDate issueDate;

    private Builder() {}

    /**
     * Sets the referenced invoice number, up to 100 characters.
     *
     * @param id the value to send
     * @return this builder
     */
    public Builder id(String id) {
      this.id = id;
      present.add("id");
      return this;
    }

    /**
     * Sets the issue date of the referenced invoice.
     *
     * @param issueDate the value to send
     * @return this builder
     */
    public Builder issueDate(LocalDate issueDate) {
      this.issueDate = issueDate;
      present.add("issue_date");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceDocumentReferenceData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoiceDocumentReferenceData(this);
    }
  }
}
