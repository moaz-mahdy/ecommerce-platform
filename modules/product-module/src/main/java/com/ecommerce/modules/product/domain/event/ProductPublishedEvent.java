package com.ecommerce.modules.product.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

public record ProductPublishedEvent(
        String productId,
        String productName,
        String vendorId
) implements DomainEvent {
}
