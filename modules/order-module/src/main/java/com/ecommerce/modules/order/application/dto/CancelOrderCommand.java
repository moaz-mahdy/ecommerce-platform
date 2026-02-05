package com.ecommerce.modules.order.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CancelOrderCommand(

        @NotNull(message = "Order ID is required")
        Long orderId,
        @NotBlank(message = "Cancellation reason is required")
        String reason
) {
}
