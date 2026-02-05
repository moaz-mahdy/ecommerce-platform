package com.ecommerce.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {

    default String eventId() {
        return UUID.randomUUID().toString();
    }

    default String eventType() {
        return this.getClass().getSimpleName();
    }

    default Instant occurredOn() {
        return Instant.now();
    }
}