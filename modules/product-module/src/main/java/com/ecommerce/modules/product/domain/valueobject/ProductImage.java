package com.ecommerce.modules.product.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

public record ProductImage(
        String url,
        String altText,
        boolean isPrimary,
        int displayOrder
) implements ValueObject {

    public ProductImage {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Image URL is required");
        }

        url = url.trim();

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("Invalid image URL format");
        }

        if (altText == null) {
            altText = "";
        }

        if (displayOrder < 0) {
            throw new IllegalArgumentException("Display order cannot be negative");
        }
    }

    public static ProductImage primary(String url, String altText) {
        return new ProductImage(url, altText, true, 0);
    }

    public static ProductImage secondary(String url, String altText, int order) {
        return new ProductImage(url, altText, false, order);
    }

    public ProductImage markAsPrimary() {
        return new ProductImage(url, altText, true, displayOrder);
    }

    public ProductImage markAsSecondary() {
        return new ProductImage(url, altText, false, displayOrder);
    }

    public ProductImage withOrder(int newOrder) {
        return new ProductImage(url, altText, isPrimary, newOrder);
    }
}
