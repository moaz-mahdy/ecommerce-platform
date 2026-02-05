package com.ecommerce.modules.product.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

public record ProductCreatedEvent(
        String productId,
        String productName,
        String vendorId
) implements DomainEvent {
}
