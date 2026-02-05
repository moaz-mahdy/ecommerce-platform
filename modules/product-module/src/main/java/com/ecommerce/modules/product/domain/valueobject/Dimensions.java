package com.ecommerce.modules.product.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

import java.math.BigDecimal;

public record Dimensions(
        BigDecimal length,
        BigDecimal width,
        BigDecimal height,
        String unit
) implements ValueObject {

    public Dimensions {
        if (length == null || length.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        if (width == null || width.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Width must be positive");
        }
        if (height == null || height.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Height must be positive");
        }
        if (unit == null || (!unit.equals("cm") && !unit.equals("inch"))) {
            throw new IllegalArgumentException("Unit must be 'cm' or 'inch'");
        }
    }

    public BigDecimal volume() {
        return length.multiply(width).multiply(height);
    }

    public String format() {
        return String.format("%.2f × %.2f × %.2f %s",
                length, width, height, unit);
    }
}
