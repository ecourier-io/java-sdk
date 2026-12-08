package io.ecourier.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Filters for listing documents. */
public final class DocumentsListOptions {
  final Map<String, List<String>> filters;

  private DocumentsListOptions(Builder builder) {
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
     * Selects delivery states to include.
     *
     * @param status delivery states to include
     * @return this builder
     */
    public Builder status(List<DocumentStatus> status) {
      filters.put("filter[status][]", status.stream().map(item -> item.value()).toList());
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
     * Selects company identifiers to include.
     *
     * @param companyId company identifiers to include
     * @return this builder
     */
    public Builder companyId(List<String> companyId) {
      filters.put("filter[company_id][]", List.copyOf(companyId));
      return this;
    }

    /**
     * Selects directions to include.
     *
     * @param direction directions to include
     * @return this builder
     */
    public Builder direction(List<Direction> direction) {
      filters.put("filter[direction][]", direction.stream().map(item -> item.value()).toList());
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
    public DocumentsListOptions build() {
      return new DocumentsListOptions(this);
    }
  }
}
