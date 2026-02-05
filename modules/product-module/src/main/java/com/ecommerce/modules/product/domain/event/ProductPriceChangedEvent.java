package com.ecommerce.modules.product.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;
import com.ecommerce.shared.domain.valueobject.Money;

public record ProductPriceChangedEvent(
        String productId,
        Money oldPrice,
        Money newPrice
) implements DomainEvent {
}
