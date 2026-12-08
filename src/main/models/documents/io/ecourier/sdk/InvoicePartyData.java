package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Supplier or customer named on an invoice. */
public final class InvoicePartyData {
  private static final List<String> REQUIRED_FIELDS =
      List.of("participant", "name", "simplified_address");
  private final OptionalFields optionalFields;
  private final ParticipantIdentifier participant;
  private final String name;
  private final SimplifiedAddressData simplifiedAddress;
  private final String registrationNumber;
  private final String vatId;
  private final InvoiceContactData contact;

  private InvoicePartyData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.participant = builder.participant;
    this.name = builder.name;
    this.simplifiedAddress = builder.simplifiedAddress;
    this.registrationNumber = builder.registrationNumber;
    this.vatId = builder.vatId;
    this.contact = builder.contact;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the party's network identifier} */
  public ParticipantIdentifier getParticipant() {
    return participant;
  }

  /** {@return the party's name, up to 200 characters} */
  public String getName() {
    return name;
  }

  /** {@return the party's postal address} */
  public SimplifiedAddressData getSimplifiedAddress() {
    return simplifiedAddress;
  }

  /** {@return the registration number, up to 50 characters} */
  public Optional<String> getRegistrationNumber() {
    return Optional.ofNullable(registrationNumber);
  }

  /** {@return the VAT registration number, up to 50 characters} */
  public Optional<String> getVatId() {
    return Optional.ofNullable(vatId);
  }

  /** {@return the contact details for the party} */
  public Optional<InvoiceContactData> getContact() {
    return Optional.ofNullable(contact);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("participant", participant == null ? null : participant.body());
    result.put("name", name);
    result.put("simplified_address", simplifiedAddress == null ? null : simplifiedAddress.body());
    optionalFields.put(result, "registration_number", registrationNumber);
    optionalFields.put(result, "vat_id", vatId);
    optionalFields.put(result, "contact", contact == null ? null : contact.body());
    return result;
  }

  @Override
  public String toString() {
    return "InvoicePartyData{participant="
        + participant
        + ", name="
        + name
        + ", simplifiedAddress="
        + simplifiedAddress
        + ", registrationNumber="
        + registrationNumber
        + ", vatId="
        + vatId
        + ", contact="
        + contact
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private ParticipantIdentifier participant;
    private String name;
    private SimplifiedAddressData simplifiedAddress;
    private String registrationNumber;
    private String vatId;
    private InvoiceContactData contact;

    private Builder() {}

    /**
     * Sets the party's network identifier.
     *
     * @param participant the value to send
     * @return this builder
     */
    public Builder participant(ParticipantIdentifier participant) {
      this.participant = participant;
      present.add("participant");
      return this;
    }

    /**
     * Sets the party's name, up to 200 characters.
     *
     * @param name the value to send
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      present.add("name");
      return this;
    }

    /**
     * Sets the party's postal address.
     *
     * @param simplifiedAddress the value to send
     * @return this builder
     */
    public Builder simplifiedAddress(SimplifiedAddressData simplifiedAddress) {
      this.simplifiedAddress = simplifiedAddress;
      present.add("simplified_address");
      return this;
    }

    /**
     * Sets the registration number, up to 50 characters.
     *
     * @param registrationNumber the value to send
     * @return this builder
     */
    public Builder registrationNumber(String registrationNumber) {
      this.registrationNumber = registrationNumber;
      present.add("registration_number");
      return this;
    }

    /**
     * Sets the VAT registration number, up to 50 characters.
     *
     * @param vatId the value to send
     * @return this builder
     */
    public Builder vatId(String vatId) {
      this.vatId = vatId;
      present.add("vat_id");
      return this;
    }

    /**
     * Sets the contact details for the party.
     *
     * @param contact the value to send
     * @return this builder
     */
    public Builder contact(InvoiceContactData contact) {
      this.contact = contact;
      present.add("contact");
      return this;
    }

    /** {@return the immutable request} */
    public InvoicePartyData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoicePartyData(this);
    }
  }
}
