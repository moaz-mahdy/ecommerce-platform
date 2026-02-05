package com.ecommerce.modules.order.domain.event;

import com.ecommerce.modules.order.domain.valueobject.ShippingAddress;
import com.ecommerce.shared.domain.event.DomainEvent;

import java.time.LocalDateTime;

public record OrderShippedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        ShippingAddress shippingAddress,
        LocalDateTime occurredAt
) implements DomainEvent {

    public OrderShippedEvent(
            Long orderId,
            String orderNumber,
            Long userId,
            ShippingAddress shippingAddress
    ) {
        this(orderId, orderNumber, userId, shippingAddress, LocalDateTime.now());
    }
}
