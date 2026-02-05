package com.ecommerce.modules.product.domain.model;

public enum ProductStatus {

    DRAFT,
    PUBLISHED,
    ARCHIVED,
    OUT_OF_STOCK;

    public boolean isAvailableForPurchase() {
        return this == PUBLISHED;
    }

    public boolean canBePublished() {
        return this == DRAFT || this == ARCHIVED;
    }
}
