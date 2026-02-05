package com.ecommerce.modules.order.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

import java.time.LocalDateTime;

public record OrderConfirmedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        LocalDateTime occurredAt
) implements DomainEvent {

    public OrderConfirmedEvent(
            Long orderId,
            String orderNumber,
            Long userId
    ) {
        this(orderId, orderNumber, userId, LocalDateTime.now());
    }

}
