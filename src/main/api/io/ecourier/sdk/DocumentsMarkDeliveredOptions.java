package io.ecourier.sdk;

/** Options for whether the document was delivered. */
public final class DocumentsMarkDeliveredOptions {
  final boolean delivered;

  private DocumentsMarkDeliveredOptions(Builder builder) {
    this.delivered = builder.delivered;
  }

  /** {@return a builder using the defaults} */
  public static Builder builder() {
    return new Builder();
  }

  /** Configures whether the document was delivered. */
  public static final class Builder {
    private boolean delivered = true;

    private Builder() {}

    /**
     * Sets the acknowledgement for a received document in Ready or Delivered status.
     *
     * @param delivered true to mark it Delivered (the default), or false to return it to Ready
     * @return this builder
     */
    public Builder delivered(boolean delivered) {
      this.delivered = delivered;
      return this;
    }

    /** {@return immutable options} */
    public DocumentsMarkDeliveredOptions build() {
      return new DocumentsMarkDeliveredOptions(this);
    }
  }
}
