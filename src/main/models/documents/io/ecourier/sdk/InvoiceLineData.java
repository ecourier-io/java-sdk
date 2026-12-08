package io.ecourier.sdk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Goods or services included in one invoice line. */
public final class InvoiceLineData {
  private static final List<String> REQUIRED_FIELDS = List.of("id", "name");
  private final OptionalFields optionalFields;
  private final String id;
  private final String name;
  private final String description;
  private final String quantity;
  private final String unitCode;
  private final String unitPrice;
  private final String lineTotal;
  private final InvoiceTaxCategoryData taxCategory;
  private final String itemId;
  private final String sellersItemId;
  private final String buyersItemId;

  private InvoiceLineData(Builder builder) {
    optionalFields = new OptionalFields(builder.present, REQUIRED_FIELDS);
    this.id = builder.id;
    this.name = builder.name;
    this.description = builder.description;
    this.quantity = builder.quantity;
    this.unitCode = builder.unitCode;
    this.unitPrice = builder.unitPrice;
    this.lineTotal = builder.lineTotal;
    this.taxCategory = builder.taxCategory;
    this.itemId = builder.itemId;
    this.sellersItemId = builder.sellersItemId;
    this.buyersItemId = builder.buyersItemId;
  }

  /** {@return a builder for this request} */
  public static Builder builder() {
    return new Builder();
  }

  /** {@return the line identifier, up to 100 characters} */
  public String getId() {
    return id;
  }

  /** {@return the item name, up to 200 characters} */
  public String getName() {
    return name;
  }

  /** {@return the item description, up to 1000 characters} */
  public Optional<String> getDescription() {
    return Optional.ofNullable(description);
  }

  /** {@return the signed decimal quantity, up to 50 characters} */
  public Optional<String> getQuantity() {
    return Optional.ofNullable(quantity);
  }

  /** {@return the unit of measure, up to 10 characters} */
  public Optional<String> getUnitCode() {
    return Optional.ofNullable(unitCode);
  }

  /** {@return the signed decimal price per unit, up to 50 characters} */
  public Optional<String> getUnitPrice() {
    return Optional.ofNullable(unitPrice);
  }

  /** {@return the signed decimal total, up to 50 characters} */
  public Optional<String> getLineTotal() {
    return Optional.ofNullable(lineTotal);
  }

  /** {@return the tax treatment of the line} */
  public Optional<InvoiceTaxCategoryData> getTaxCategory() {
    return Optional.ofNullable(taxCategory);
  }

  /** {@return the item identifier, 8 or 12 to 14 digits} */
  public Optional<String> getItemId() {
    return Optional.ofNullable(itemId);
  }

  /** {@return the seller's item identifier, up to 100 characters} */
  public Optional<String> getSellersItemId() {
    return Optional.ofNullable(sellersItemId);
  }

  /** {@return the buyer's item identifier, up to 100 characters} */
  public Optional<String> getBuyersItemId() {
    return Optional.ofNullable(buyersItemId);
  }

  Map<String, Object> body() {
    var result = new LinkedHashMap<String, Object>();
    result.put("id", id);
    result.put("name", name);
    optionalFields.put(result, "description", description);
    optionalFields.put(result, "quantity", quantity);
    optionalFields.put(result, "unit_code", unitCode);
    optionalFields.put(result, "unit_price", unitPrice);
    optionalFields.put(result, "line_total", lineTotal);
    optionalFields.put(result, "tax_category", taxCategory == null ? null : taxCategory.body());
    optionalFields.put(result, "item_id", itemId);
    optionalFields.put(result, "sellers_item_id", sellersItemId);
    optionalFields.put(result, "buyers_item_id", buyersItemId);
    return result;
  }

  @Override
  public String toString() {
    return "InvoiceLineData{id="
        + id
        + ", name="
        + name
        + ", description="
        + description
        + ", quantity="
        + quantity
        + ", unitCode="
        + unitCode
        + ", unitPrice="
        + unitPrice
        + ", lineTotal="
        + lineTotal
        + ", taxCategory="
        + taxCategory
        + ", itemId="
        + itemId
        + ", sellersItemId="
        + sellersItemId
        + ", buyersItemId="
        + buyersItemId
        + "}";
  }

  /** Collects the fields to include in this request. */
  public static final class Builder {
    private final Set<String> present = new HashSet<>();

    private String id;
    private String name;
    private String description;
    private String quantity;
    private String unitCode;
    private String unitPrice;
    private String lineTotal;
    private InvoiceTaxCategoryData taxCategory;
    private String itemId;
    private String sellersItemId;
    private String buyersItemId;

    private Builder() {}

    /**
     * Sets the line identifier, up to 100 characters.
     *
     * @param id the value to send
     * @return this builder
     */
    public Builder id(String id) {
      this.id = id;
      present.add("id");
      return this;
    }

    /**
     * Sets the item name, up to 200 characters.
     *
     * @param name the value to send
     * @return this builder
     */
    public Builder name(String name) {
      this.name = name;
      present.add("name");
      return this;
    }

    /**
     * Sets the item description, up to 1000 characters.
     *
     * @param description the value to send
     * @return this builder
     */
    public Builder description(String description) {
      this.description = description;
      present.add("description");
      return this;
    }

    /**
     * Sets the signed decimal quantity, up to 50 characters.
     *
     * @param quantity the value to send
     * @return this builder
     */
    public Builder quantity(String quantity) {
      this.quantity = quantity;
      present.add("quantity");
      return this;
    }

    /**
     * Sets the unit of measure, up to 10 characters.
     *
     * @param unitCode the value to send
     * @return this builder
     */
    public Builder unitCode(String unitCode) {
      this.unitCode = unitCode;
      present.add("unit_code");
      return this;
    }

    /**
     * Sets the signed decimal price per unit, up to 50 characters.
     *
     * @param unitPrice the value to send
     * @return this builder
     */
    public Builder unitPrice(String unitPrice) {
      this.unitPrice = unitPrice;
      present.add("unit_price");
      return this;
    }

    /**
     * Sets the signed decimal total, up to 50 characters.
     *
     * @param lineTotal the value to send
     * @return this builder
     */
    public Builder lineTotal(String lineTotal) {
      this.lineTotal = lineTotal;
      present.add("line_total");
      return this;
    }

    /**
     * Sets the tax treatment of the line.
     *
     * @param taxCategory the value to send
     * @return this builder
     */
    public Builder taxCategory(InvoiceTaxCategoryData taxCategory) {
      this.taxCategory = taxCategory;
      present.add("tax_category");
      return this;
    }

    /**
     * Sets the item identifier, 8 or 12 to 14 digits.
     *
     * @param itemId the value to send
     * @return this builder
     */
    public Builder itemId(String itemId) {
      this.itemId = itemId;
      present.add("item_id");
      return this;
    }

    /**
     * Sets the seller's item identifier, up to 100 characters.
     *
     * @param sellersItemId the value to send
     * @return this builder
     */
    public Builder sellersItemId(String sellersItemId) {
      this.sellersItemId = sellersItemId;
      present.add("sellers_item_id");
      return this;
    }

    /**
     * Sets the buyer's item identifier, up to 100 characters.
     *
     * @param buyersItemId the value to send
     * @return this builder
     */
    public Builder buyersItemId(String buyersItemId) {
      this.buyersItemId = buyersItemId;
      present.add("buyers_item_id");
      return this;
    }

    /** {@return the immutable request} */
    public InvoiceLineData build() {
      for (String required : REQUIRED_FIELDS) {
        if (!present.contains(required)) {
          throw new IllegalArgumentException("Missing field " + required);
        }
      }
      return new InvoiceLineData(this);
    }
  }
}
