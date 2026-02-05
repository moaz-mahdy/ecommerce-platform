package com.ecommerce.modules.order.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;
import com.ecommerce.shared.domain.valueobject.Money;

import java.time.LocalDateTime;

public record OrderPaymentCompletedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        Money paidAmount,
        String paymentMethod,
        String transactionId,
        LocalDateTime occurredAt
) implements DomainEvent {

    public OrderPaymentCompletedEvent(
            Long orderId,
            String orderNumber,
            Long userId,
            Money paidAmount,
            String paymentMethod,
            String transactionId
    ) {
        this(orderId, orderNumber, userId, paidAmount, paymentMethod, transactionId, LocalDateTime.now());
    }
}
