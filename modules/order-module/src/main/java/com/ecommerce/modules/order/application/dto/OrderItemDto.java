package com.ecommerce.modules.order.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderItemDto(

        Long id,
        @NotNull(message = "Product ID is required")
        Long productId,
        String productName,
        String sku,
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity,
        @NotNull(message = "Unit price is required")
        BigDecimal unitPrice,
        String currency,
        BigDecimal totalPrice
) {
}
