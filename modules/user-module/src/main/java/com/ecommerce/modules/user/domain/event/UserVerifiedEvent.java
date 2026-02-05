package com.ecommerce.modules.user.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

public record UserVerifiedEvent(
        String userId,
        String email
) implements DomainEvent {
}
