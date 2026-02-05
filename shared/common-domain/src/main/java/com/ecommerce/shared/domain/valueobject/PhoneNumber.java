package com.ecommerce.shared.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;
import java.util.regex.Pattern;

public record PhoneNumber(String countryCode, String number) implements ValueObject {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9\\s\\-()]+$");

    public PhoneNumber {
        if (countryCode == null || countryCode.isBlank()) {
            throw new IllegalArgumentException("Country code is required");
        }
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        // تنظيف الـ country code
        countryCode = countryCode.trim().replaceAll("\\s+", "");
        if (!countryCode.startsWith("+")) {
            countryCode = "+" + countryCode;
        }

        number = number.trim();

        if (!PHONE_PATTERN.matcher(number).matches()) {
            throw new IllegalArgumentException("Phone number contains invalid characters" + number);
        }
    }

    public static PhoneNumber fromInternational(String fullNumber) {
        if (fullNumber == null || fullNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        fullNumber = fullNumber.trim();
        if (!fullNumber.startsWith("+")) {
            throw new IllegalArgumentException("Phone number must start with '+' sign");
        }

        String cleaned = fullNumber.substring(1).replaceAll("\\s+", "");

        String code;
        String num;

        if (cleaned.startsWith("20")) {
            code = "+20";
            num = cleaned.substring(2);
        } else if (cleaned.startsWith("971")) {
            code = "+971";
            num = cleaned.substring(3);
        } else if (cleaned.startsWith("966")) {
            code = "+966";
            num = cleaned.substring(3);
        } else if (cleaned.length() >= 3) {
            code = "+" + cleaned.substring(0, 2);
            num = cleaned.substring(2);
        } else {
            throw new IllegalArgumentException("Phone number is too short to determine country code: " + fullNumber);
        }

        return new PhoneNumber(code, num);
    }

    public String toInternational() {
        return countryCode + number.replaceAll("\\s+", "");
    }

    public String format() {
        String clean = number.replaceAll("\\s+", "");
        if (clean.length() == 10) {
            return countryCode + " " +
                    clean.substring(0, 3) + " " +
                    clean.substring(3, 6) + " " +
                    clean.substring(6);
        }
        return countryCode + " " + number;
    }

    @Override
    public String toString() {
        return format();
    }
}
