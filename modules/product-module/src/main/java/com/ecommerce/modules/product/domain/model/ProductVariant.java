package com.ecommerce.modules.product.domain.model;

import com.ecommerce.modules.product.domain.valueobject.SKU;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.model.Entity;
import com.ecommerce.shared.domain.valueobject.Money;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ProductVariant extends Entity<String> {

    private String productId;
    private SKU sku;
    private Money price;
    private final Map<String, String> attributes = new HashMap<>();
    private boolean available;
    private int stockQuantity;

    protected ProductVariant() {
        super();
    }

    public static ProductVariant create(
            String productId,
            SKU sku,
            Money price,
            Map<String, String> attributes
    ) {
        validateProductId(productId);

        if (sku == null) {
            throw new DomainException("SKU is required");
        }
        if (price == null) {
            throw new DomainException("Price is required");
        }
        if (!price.isPositive()) {
            throw new DomainException("Price must be positive");
        }

        ProductVariant variant = new ProductVariant();
        variant.productId = productId;
        variant.sku = sku;
        variant.price = price;

        if (attributes != null) {
            variant.attributes.putAll(attributes);
        }

        variant.available = true;
        variant.stockQuantity = 0;

        return variant;
    }

    public static ProductVariant reconstitute(
            String id,
            String productId,
            SKU sku,
            Money price,
            Map<String, String> attributes,
            boolean available,
            int stockQuantity
    ) {
        ProductVariant variant = new ProductVariant();
        variant.setId(id);
        variant.productId = productId;
        variant.sku = sku;
        variant.price = price;
        if (attributes != null) {
            variant.attributes.putAll(attributes);
        }
        variant.available = available;
        variant.stockQuantity = stockQuantity;

        return variant;
    }

    public void updatePrice(Money newPrice) {
        if (newPrice == null) {
            throw new DomainException("Price is required");
        }
        if (!newPrice.isPositive()) {
            throw new DomainException("Price must be positive");
        }

        this.price = newPrice;
    }

    public void updateAttributes(Map<String, String> newAttributes) {
        if (newAttributes == null) {
            throw new DomainException("Attributes cannot be null");
        }

        this.attributes.clear();
        this.attributes.putAll(newAttributes);
    }

    public void makeAvailable() {
        this.available = true;
    }

    public void makeUnavailable() {
        this.available = false;
    }

    public void updateStock(int quantity) {
        if (quantity < 0) {
            throw new DomainException("Stock quantity cannot be negative");
        }
        this.stockQuantity = quantity;
    }

    public void reserveStock(int quantity) {
        if (quantity <= 0) {
            throw new DomainException("Quantity must be positive");
        }
        if (stockQuantity < quantity) {
            throw new DomainException(
                    String.format("Insufficient stock. Available: %d, Requested: %d",
                            stockQuantity, quantity)
            );
        }

        this.stockQuantity -= quantity;
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public boolean isAvailableForPurchase() {
        return available && isInStock();
    }

    public String getAttribute(String key) {
        return attributes.get(key);
    }

    public boolean hasAttribute(String key) {
        return attributes.containsKey(key);
    }

    public Map<String, String> getAttributes() {
        return Map.copyOf(attributes);
    }

    private static void validateProductId(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new DomainException("Product ID is required");
        }
    }
}
