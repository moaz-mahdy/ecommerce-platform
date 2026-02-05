package com.ecommerce.modules.order.application.dto;

import jakarta.validation.constraints.NotBlank;

public record ShippingAddressDto(

        @NotBlank(message = "Full name is required")
        String fullName,
        @NotBlank(message = "Phone number is required")
        String phoneNumber,
        @NotBlank(message = "Street address is required")
        String streetAddress,
        @NotBlank(message = "City is required")
        String city,
        String state,
        String postalCode,
        @NotBlank(message = "Country is required")
        String country
) {
}
