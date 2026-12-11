package io.ecourier.sdk;

import java.util.Optional;

/**
 * A contact on the participant's business card. Each getter returns an empty {@link Optional} when
 * the card supplies no value for that field.
 */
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

  /** {@return the contact type as free text, exactly as supplied on the business card} */
  public Optional<String> getType() {
    return type;
  }

  /** {@return the contact's name on the business card} */
  public Optional<String> getName() {
    return name;
  }

  /** {@return the contact's telephone number on the business card} */
  public Optional<String> getPhoneNumber() {
    return phoneNumber;
  }

  /** {@return the contact's email address on the business card} */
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
