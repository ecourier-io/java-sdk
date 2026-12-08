package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The postal address of an invoice party. */
public final class SimplifiedAddressData {
  private final String streetName;
  private final String city;
  private final String postalCode;
  private final String country;

  private SimplifiedAddressData(Builder builder) {
    this.streetName = builder.streetName;
    this.city = builder.city;
    this.postalCode = builder.postalCode;
    this.country = builder.country;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the street address, up to 200 characters} */
  public String getStreetName() {
    return streetName;
  }

  /** {@return the city, up to 100 characters} */
  public String getCity() {
    return city;
  }

  /** {@return the postal code, up to 20 characters} */
  public String getPostalCode() {
    return postalCode;
  }

  /** {@return the country of the address} */
  public String getCountry() {
    return country;
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("street_name", streetName);
    result.put("city", city);
    result.put("postal_code", postalCode);
    result.put("country", country);
    return result;
  }

  @Override
  public String toString() {
    return "SimplifiedAddressData{streetName="
        + streetName
        + ", city="
        + city
        + ", postalCode="
        + postalCode
        + ", country="
        + country
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String streetName;
    private String city;
    private String postalCode;
    private String country;

    private Builder() {}

    /**
     * Sets the street address, up to 200 characters.
     *
     * @param streetName the value to send
     * @return this builder
     */
    public Builder streetName(String streetName) {
      this.streetName = streetName;
      present.add("street_name");
      return this;
    }

    /**
     * Sets the city, up to 100 characters.
     *
     * @param city the value to send
     * @return this builder
     */
    public Builder city(String city) {
      this.city = city;
      present.add("city");
      return this;
    }

    /**
     * Sets the postal code, up to 20 characters.
     *
     * @param postalCode the value to send
     * @return this builder
     */
    public Builder postalCode(String postalCode) {
      this.postalCode = postalCode;
      present.add("postal_code");
      return this;
    }

    /**
     * Sets the country of the address.
     *
     * @param country the value to send
     * @return this builder
     */
    public Builder country(String country) {
      this.country = country;
      present.add("country");
      return this;
    }

    /** {@return the immutable request} */
    public SimplifiedAddressData build() {
      for (String required : List.of("street_name", "city", "postal_code", "country")) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new SimplifiedAddressData(this);
    }
  }
}
