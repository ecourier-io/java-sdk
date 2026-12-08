package io.ecourier.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Filters for listing companies. */
public final class CompaniesListOptions {
  final Map<String, List<String>> filters;

  private CompaniesListOptions(Builder builder) {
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
     * Selects registration numbers to include.
     *
     * @param companyNo registration numbers to include
     * @return this builder
     */
    public Builder companyNo(List<String> companyNo) {
      filters.put("filter[company_no][]", List.copyOf(companyNo));
      return this;
    }

    /**
     * Selects countries of registration.
     *
     * @param country countries of registration
     * @return this builder
     */
    public Builder country(List<String> country) {
      filters.put("filter[country][]", List.copyOf(country));
      return this;
    }

    /**
     * Selects company names to match.
     *
     * @param name company names to match
     * @return this builder
     */
    public Builder name(List<String> name) {
      filters.put("filter[name][]", List.copyOf(name));
      return this;
    }

    /**
     * Selects whether the agreement is signed.
     *
     * @param signed whether the agreement is signed
     * @return this builder
     */
    public Builder signed(boolean signed) {
      filters.put("filter[signed]", List.of(String.valueOf(signed)));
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
    public CompaniesListOptions build() {
      return new CompaniesListOptions(this);
    }
  }
}
