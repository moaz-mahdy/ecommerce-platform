package com.ecommerce.modules.order.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

import java.time.LocalDateTime;

public record OrderPaymentFailedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        String failureReason,
        LocalDateTime occurredAt
) implements DomainEvent {

    public OrderPaymentFailedEvent(
            Long orderId,
            String orderNumber,
            Long userId,
            String failureReason
    ) {
        this(orderId, orderNumber, userId, failureReason, LocalDateTime.now());
    }
}
