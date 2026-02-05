package com.ecommerce.modules.product.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

import java.math.BigDecimal;

public record Weight(BigDecimal value, String unit) implements ValueObject {

    public Weight {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        if (unit == null || (!unit.equals("kg") && !unit.equals("g") && !unit.equals("lb"))) {
            throw new IllegalArgumentException("Unit must be 'kg', 'g', or 'lb'");
        }
    }

    public static Weight kg(BigDecimal value) {
        return new Weight(value, "kg");
    }

    public static Weight grams(BigDecimal value) {
        return new Weight(value, "g");
    }

    public BigDecimal toKg() {
        return switch (unit) {
            case "kg" -> value;
            case "g" -> value.divide(BigDecimal.valueOf(1000));
            case "lb" -> value.multiply(BigDecimal.valueOf(0.453592));
            default -> value;
        };
    }

    public String format() {
        return String.format("%.2f %s", value, unit);
    }
}
