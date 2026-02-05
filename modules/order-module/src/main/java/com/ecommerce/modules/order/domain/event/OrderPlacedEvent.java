package com.ecommerce.modules.order.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;
import com.ecommerce.shared.domain.valueobject.Money;

import java.time.LocalDateTime;
import java.util.List;

public record OrderPlacedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        Money totalAmount,
        List<OrderItemInfo> items,
        LocalDateTime occurredAt
) implements DomainEvent {

    public OrderPlacedEvent(
            Long orderId,
            String orderNumber,
            Long userId,
            Money totalAmount,
            List<OrderItemInfo> items
    ) {
        this(orderId, orderNumber, userId, totalAmount, items, LocalDateTime.now());
    }

    public record OrderItemInfo(
            Long productId,
            int quantity
    ) {
        public OrderItemInfo {
            if (productId == null || productId <= 0) {
                throw new IllegalArgumentException("Product ID must be positive");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be positive");
            }
        }
    }
}
