package io.ecourier.sdk;

import java.util.Optional;

/** A contact on the business card of a participant that was looked up. */
public final class ParticipantLookupContactData {
  private final Optional<String> type;
  private final Optional<String> name;
  private final Optional<String> phoneNumber;
  private final Optional<String> email;

  ParticipantLookupContactData(Fields fields) {
    type = fields.optional("type", Fields::string);
    name = fields.optional("name", Fields::string);
    phoneNumber = fields.optional("phoneNumber", Fields::string);
    email = fields.optional("email", Fields::string);
  }

  /** {@return the kind of contact, as the business card describes it, when given} */
  public Optional<String> getType() {
    return type;
  }

  /** {@return the name of the person or department, when given} */
  public Optional<String> getName() {
    return name;
  }

  /** {@return the telephone number, when given} */
  public Optional<String> getPhoneNumber() {
    return phoneNumber;
  }

  /** {@return the email address, when given} */
  public Optional<String> getEmail() {
    return email;
  }

  @Override
  public String toString() {
    return "ParticipantLookupContactData{type="
        + type.orElse(null)
        + ", name="
        + name.orElse(null)
        + ", phoneNumber="
        + phoneNumber.orElse(null)
        + ", email="
        + email.orElse(null)
        + "}";
  }
}
