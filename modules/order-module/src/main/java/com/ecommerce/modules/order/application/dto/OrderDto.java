package com.ecommerce.modules.order.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(

        Long id,
        Long userId,
        String orderNumber,
        String status,
        List<OrderItemDto> items,
        ShippingAddressDto shippingAddress,
        BigDecimal totalAmount,
        String currency,
        Integer itemsCount,
        Integer totalQuantity,
        LocalDateTime orderedAt,
        LocalDateTime confirmedAt,
        LocalDateTime shippedAt,
        LocalDateTime deliveredAt,
        LocalDateTime cancelledAt,
        String cancellationReason
) {
}
