package io.ecourier.sdk;

import java.time.Duration;

/** Connection settings for the eCourier API. */
public final class EcourierClientOptions {
  final String baseUrl;
  final Duration connectTimeout;
  final Duration requestTimeout;

  private EcourierClientOptions(Builder builder) {
    baseUrl = builder.baseUrl;
    connectTimeout = positive(builder.connectTimeout, "connectTimeout");
    requestTimeout = positive(builder.requestTimeout, "requestTimeout");
  }

  private static Duration positive(Duration duration, String name) {
    if (duration == null || duration.isNegative() || duration.isZero()) {
      throw new IllegalArgumentException(name + " must be positive");
    }
    return duration;
  }

  /** {@return a builder using the production API and default timeouts} */
  public static Builder builder() {
    return new Builder();
  }

  /** Overrides individual settings before creating a client. */
  public static final class Builder {
    private String baseUrl = "https://api.ecourier.io/v1";
    private Duration connectTimeout = Duration.ofSeconds(10);
    private Duration requestTimeout = Duration.ofSeconds(100);

    private Builder() {}

    /**
     * Sets the complete API URL, including its version path.
     *
     * @param baseUrl absolute HTTPS URL, or HTTP on loopback
     * @return this builder
     */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /**
     * Bounds the wait for a connection.
     *
     * @param connectTimeout a positive duration, default ten seconds
     * @return this builder
     */
    public Builder connectTimeout(Duration connectTimeout) {
      this.connectTimeout = connectTimeout;
      return this;
    }

    /**
     * Bounds a request, including the body for buffered responses. A download is not cut off while
     * it arrives. A read of one gives up when no bytes arrive for this long.
     *
     * @param requestTimeout a positive duration, default one hundred seconds
     * @return this builder
     */
    public Builder requestTimeout(Duration requestTimeout) {
      this.requestTimeout = requestTimeout;
      return this;
    }

    /** {@return the immutable settings} */
    public EcourierClientOptions build() {
      return new EcourierClientOptions(this);
    }
  }
}
