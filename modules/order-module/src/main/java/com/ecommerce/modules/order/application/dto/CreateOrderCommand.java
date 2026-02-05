package com.ecommerce.modules.order.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderCommand(

        @NotNull(message = "User ID is required")
        Long userId,

        @NotEmpty(message = "Order must have at least one item")
        @Valid
        List<CreateOrderItemDto> items,

        @NotNull(message = "Shipping address is required")
        @Valid
        ShippingAddressDto shippingAddress
) {
    public record CreateOrderItemDto(

            @NotNull(message = "Product ID is required")
            Long productId,

            @NotNull(message = "Quantity is required")
            Integer quantity
    ) {
    }
}
