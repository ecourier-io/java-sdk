package io.ecourier.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Filters for listing participants. */
public final class ParticipantsListOptions {
  final Map<String, List<String>> filters;

  private ParticipantsListOptions(Builder builder) {
    filters = Map.copyOf(builder.filters);
  }

  /** {@return a builder with default pagination} */
  public static Builder builder() {
    return new Builder();
  }

  /** Configures the list request. */
  public static final class Builder {
    private final Map<String, List<String>> filters = new LinkedHashMap<>();

    private Builder() {}

    /**
     * Selects company identifiers.
     *
     * @param companyId company identifiers
     * @return this builder
     */
    public Builder companyId(List<String> companyId) {
      filters.put("filter[company_id][]", List.copyOf(companyId));
      return this;
    }

    /**
     * Selects identifier schemes.
     *
     * @param scheme identifier schemes
     * @return this builder
     */
    public Builder scheme(List<IdentifierScheme> scheme) {
      filters.put("filter[scheme][]", scheme.stream().map(item -> item.value()).toList());
      return this;
    }

    /**
     * Selects networks to include.
     *
     * @param channel networks to include
     * @return this builder
     */
    public Builder channel(List<Channel> channel) {
      filters.put("filter[channel][]", channel.stream().map(item -> item.value()).toList());
      return this;
    }

    /**
     * Sets the requested page size.
     *
     * @param perPage items per page, from 1 to 100, default 25
     * @return this builder
     */
    public Builder perPage(int perPage) {
      filters.put("per_page", List.of(String.valueOf(perPage)));
      return this;
    }

    /** {@return the immutable list options} */
    public ParticipantsListOptions build() {
      return new ParticipantsListOptions(this);
    }
  }
}
