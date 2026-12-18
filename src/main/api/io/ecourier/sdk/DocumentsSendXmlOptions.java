package io.ecourier.sdk;

/** Idempotency options for a XML submission. */
public final class DocumentsSendXmlOptions {
  final String idempotencyKey;
  final Integer idempotencyKeyTtl;

  private DocumentsSendXmlOptions(Builder builder) {
    idempotencyKey = builder.idempotencyKey;
    idempotencyKeyTtl = builder.idempotencyKeyTtl;
  }

  /** {@return a builder with both headers omitted} */
  public static Builder builder() {
    return new Builder();
  }

  /** Configures replay of a submission. */
  public static final class Builder {
    private String idempotencyKey;
    private Integer idempotencyKeyTtl;

    private Builder() {}

    /**
     * Identifies repeated attempts at the same submission.
     *
     * @param idempotencyKey the caller's key
     * @return this builder
     */
    public Builder idempotencyKey(String idempotencyKey) {
      this.idempotencyKey = idempotencyKey;
      return this;
    }

    /**
     * Sets the key lifetime.
     *
     * @param idempotencyKeyTtl lifetime in seconds
     * @return this builder
     */
    public Builder idempotencyKeyTtl(int idempotencyKeyTtl) {
      this.idempotencyKeyTtl = idempotencyKeyTtl;
      return this;
    }

    /** {@return immutable submission options} */
    public DocumentsSendXmlOptions build() {
      return new DocumentsSendXmlOptions(this);
    }
  }
}
