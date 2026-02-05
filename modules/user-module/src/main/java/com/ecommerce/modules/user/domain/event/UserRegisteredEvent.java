package com.ecommerce.modules.user.domain.event;

import com.ecommerce.shared.domain.event.DomainEvent;

public record UserRegisteredEvent(
        String userId,
        String email,
        String fullName
) implements DomainEvent {
}
