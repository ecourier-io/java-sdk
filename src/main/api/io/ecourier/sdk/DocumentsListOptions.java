package io.ecourier.sdk;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Filters for listing documents. */
public final class DocumentsListOptions {
  private static final DateTimeFormatter TIMESTAMP =
      new DateTimeFormatterBuilder().appendInstant(-1).toFormatter();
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

    /**
     * Filters by business document types.
     *
     * @param type business document types
     * @return this builder
     */
    public Builder type(List<DocumentType> type) {
      filters.put("filter[type][]", type.stream().map(DocumentType::value).toList());
      return this;
    }

    /**
     * Filters by exact business document numbers.
     *
     * @param ublId exact business document numbers
     * @return this builder
     */
    public Builder ublId(List<String> ublId) {
      filters.put("filter[ubl_id][]", List.copyOf(ublId));
      return this;
    }

    /**
     * Filters by exact business document UUIDs.
     *
     * @param ublUuid exact business document UUIDs
     * @return this builder
     */
    public Builder ublUuid(List<String> ublUuid) {
      filters.put("filter[ubl_uuid][]", List.copyOf(ublUuid));
      return this;
    }

    /**
     * Filters by inclusive lower bound on creation time.
     *
     * @param createdFrom inclusive lower bound on creation time
     * @return this builder
     */
    public Builder createdFrom(Instant createdFrom) {
      filters.put("filter[created_from]", List.of(TIMESTAMP.format(createdFrom)));
      return this;
    }

    /**
     * Filters by exclusive upper bound on creation time.
     *
     * @param createdTo exclusive upper bound on creation time
     * @return this builder
     */
    public Builder createdTo(Instant createdTo) {
      filters.put("filter[created_to]", List.of(TIMESTAMP.format(createdTo)));
      return this;
    }

    /** {@return the immutable list options} */
    public DocumentsListOptions build() {
      return new DocumentsListOptions(this);
    }
  }
}
