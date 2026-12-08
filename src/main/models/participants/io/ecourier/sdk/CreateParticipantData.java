package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Registers a participant on one or more networks. */
public final class CreateParticipantData {
  private static final List<String> REQUIRED_FIELDS = List.of("company_id", "scheme", "channels");
  private final OptionalFields optionalFields;
  private final String companyId;
  private final IdentifierScheme scheme;
  private final String identifier;
  private final List<Channel> channels;
  private final String capabilitySetId;

  private CreateParticipantData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.companyId = builder.companyId;
    this.scheme = builder.scheme;
    this.identifier = builder.identifier;
    this.channels = builder.channels;
    this.capabilitySetId = builder.capabilitySetId;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the company for which the participant is registered} */
  public String getCompanyId() {
    return companyId;
  }

  /** {@return the identifier scheme} */
  public IdentifierScheme getScheme() {
    return scheme;
  }

  /**
   * {@return the network identifier, up to 50 characters, or an empty Optional if none was
   * supplied}
   */
  public Optional<String> getIdentifier() {
    return Optional.ofNullable(identifier);
  }

  /** {@return the networks to register on, at least one} */
  public List<Channel> getChannels() {
    return channels;
  }

  /** {@return the capability set, or an empty Optional if omitted or explicitly set to null} */
  public Optional<String> getCapabilitySetId() {
    return Optional.ofNullable(capabilitySetId);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("company_id", companyId);
    result.put("scheme", scheme == null ? null : scheme.value());
    optionalFields.put(result, "identifier", identifier);
    result.put(
        "channels", channels == null ? null : channels.stream().map(item -> item.value()).toList());
    optionalFields.put(result, "capability_set_id", capabilitySetId);
    return result;
  }

  @Override
  public String toString() {
    return "CreateParticipantData{companyId="
        + companyId
        + ", scheme="
        + scheme
        + ", identifier="
        + identifier
        + ", channels="
        + channels
        + ", capabilitySetId="
        + capabilitySetId
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String companyId;
    private IdentifierScheme scheme;
    private String identifier;
    private List<Channel> channels;
    private String capabilitySetId;

    private Builder() {}

    /**
     * Sets the company for which the participant is registered.
     *
     * @param companyId the value to send
     * @return this builder
     */
    public Builder companyId(String companyId) {
      this.companyId = companyId;
      present.add("company_id");
      return this;
    }

    /**
     * Sets the identifier scheme.
     *
     * @param scheme the value to send
     * @return this builder
     */
    public Builder scheme(IdentifierScheme scheme) {
      this.scheme = scheme;
      present.add("scheme");
      return this;
    }

    /**
     * Sets the network identifier, up to 50 characters, or null to assign a GLN.
     *
     * @param identifier the value to send
     * @return this builder
     */
    public Builder identifier(String identifier) {
      this.identifier = identifier;
      present.add("identifier");
      return this;
    }

    /**
     * Sets the networks to register on, at least one.
     *
     * @param channels the value to send
     * @return this builder
     */
    public Builder channels(List<Channel> channels) {
      this.channels = (channels == null ? null : List.copyOf(channels));
      present.add("channels");
      return this;
    }

    /**
     * Sets the capability set, or null to use the default.
     *
     * @param capabilitySetId the value to send
     * @return this builder
     */
    public Builder capabilitySetId(String capabilitySetId) {
      this.capabilitySetId = capabilitySetId;
      present.add("capability_set_id");
      return this;
    }

    /** {@return the immutable request} */
    public CreateParticipantData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new CreateParticipantData(this);
    }
  }
}
