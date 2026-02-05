package com.ecommerce.shared.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;
import java.util.regex.Pattern;

public record Email(String value) implements ValueObject {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or empty");
        }

        value = value.trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Email must be valid " + value);
        }
    }

    public String domain() {
        return value.substring(value.indexOf('@') + 1);
    }

    public String localPart() {
        return value.substring(0, value.indexOf('@'));
    }

    public String mask() {
        String local = localPart();
        String masked = local.charAt(0) + "***";
        return masked + "@" + domain();
    }

    @Override
    public String toString() {
        return value;
    }
}
