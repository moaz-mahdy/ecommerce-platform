package com.ecommerce.modules.order.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

public record ShippingAddress(
        String fullName,
        String phoneNumber,
        String streetAddress,
        String city,
        String state,
        String postalCode,
        String country
) implements ValueObject {

    public ShippingAddress {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (streetAddress == null || streetAddress.isBlank()) {
            throw new IllegalArgumentException("Street address is required");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Country is required");
        }

        fullName = fullName.trim();
        phoneNumber = phoneNumber.trim();
        streetAddress = streetAddress.trim();
        city = city.trim();
        country = country.trim();
        state = state != null ? state.trim() : null;
        postalCode = postalCode != null ? postalCode.trim() : null;
    }

    public static ShippingAddress of(
            String fullName,
            String phoneNumber,
            String streetAddress,
            String city,
            String country
    ) {
        return new ShippingAddress(
                fullName,
                phoneNumber,
                streetAddress,
                city,
                null,
                null,
                country
        );
    }

    public static ShippingAddress complete(
            String fullName,
            String phoneNumber,
            String streetAddress,
            String city,
            String state,
            String postalCode,
            String country
    ) {
        return new ShippingAddress(
                fullName,
                phoneNumber,
                streetAddress,
                city,
                state,
                postalCode,
                country
        );
    }

    public String getFormattedAddress() {
        StringBuilder formatted = new StringBuilder();
        formatted.append(streetAddress).append(", ");
        formatted.append(city);

        if (state != null && !state.isBlank()) {
            formatted.append(", ").append(state);
        }

        if (postalCode != null && !postalCode.isBlank()) {
            formatted.append(" ").append(postalCode);
        }

        formatted.append(", ").append(country);

        return formatted.toString();
    }

    public ShippingAddress withFullName(String newFullName) {
        return new ShippingAddress(
                newFullName,
                phoneNumber,
                streetAddress,
                city,
                state,
                postalCode,
                country
        );
    }

    public ShippingAddress withPhoneNumber(String newPhoneNumber) {
        return new ShippingAddress(
                fullName,
                newPhoneNumber,
                streetAddress,
                city,
                state,
                postalCode,
                country
        );
    }
}
