package com.ecommerce.modules.product.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

public record SKU(String value) implements ValueObject {

    public SKU {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be empty");
        }

        value = value.trim().toUpperCase();

        if (value.length() > 50) {
            throw new IllegalArgumentException("SKU cannot exceed 50 characters");
        }

        if (!value.matches("^[A-Z0-9-]+$")) {
            throw new IllegalArgumentException(
                    "SKU can only contain letters, numbers, and hyphens"
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
