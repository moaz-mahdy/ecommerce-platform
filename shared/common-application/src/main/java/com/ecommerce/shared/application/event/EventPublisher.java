package com.ecommerce.shared.application.event;

import com.ecommerce.shared.domain.event.DomainEvent;

public interface EventPublisher {

    void publish(DomainEvent event);

    default void publishAll(Iterable<DomainEvent> events) {
        events.forEach(this::publish);
    }
}
