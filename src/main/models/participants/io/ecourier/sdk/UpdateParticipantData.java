package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Changes selected parts of a participant's registration. */
public final class UpdateParticipantData {
  private final Set<String> present;
  private final List<Channel> channels;
  private final String capabilitySetId;

  private UpdateParticipantData(Builder builder) {
    present = Set.copyOf(builder.present);
    this.channels = builder.channels;
    this.capabilitySetId = builder.capabilitySetId;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the networks to register on, at least one} */
  public Optional<List<Channel>> getChannels() {
    return Optional.ofNullable(channels);
  }

  /** {@return the capability set, or an empty Optional if omitted or explicitly set to null} */
  public Optional<String> getCapabilitySetId() {
    return Optional.ofNullable(capabilitySetId);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    if (present.contains("channels")) {
      result.put(
          "channels",
          channels == null ? null : channels.stream().map(item -> item.value()).toList());
    }
    if (present.contains("capability_set_id")) {
      result.put("capability_set_id", capabilitySetId);
    }
    return result;
  }

  @Override
  public String toString() {
    return "UpdateParticipantData{channels="
        + channels
        + ", capabilitySetId="
        + capabilitySetId
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private List<Channel> channels;
    private String capabilitySetId;

    private Builder() {}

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
     * Sets the capability set, or null to restore the default.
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
    public UpdateParticipantData build() {
      return new UpdateParticipantData(this);
    }
  }
}
