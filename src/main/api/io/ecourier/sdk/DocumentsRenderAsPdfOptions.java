package io.ecourier.sdk;

/** Options for the rendering language. */
public final class DocumentsRenderAsPdfOptions {
  final Locale locale;

  private DocumentsRenderAsPdfOptions(Builder builder) {
    this.locale = builder.locale;
  }

  /** {@return a builder using the defaults} */
  public static Builder builder() {
    return new Builder();
  }

  /** Configures the rendering language. */
  public static final class Builder {
    private Locale locale;

    private Builder() {}

    /**
     * Selects the rendering language.
     *
     * @param locale the rendering language
     * @return this builder
     */
    public Builder locale(Locale locale) {
      this.locale = locale;
      return this;
    }

    /** {@return immutable options} */
    public DocumentsRenderAsPdfOptions build() {
      return new DocumentsRenderAsPdfOptions(this);
    }
  }
}
