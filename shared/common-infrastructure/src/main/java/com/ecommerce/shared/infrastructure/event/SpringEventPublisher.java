package com.ecommerce.shared.infrastructure.event;

import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringEventPublisher implements EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing event: {} - ID: {}",
                event.eventType(),
                event.eventId()
        );

        applicationEventPublisher.publishEvent(event);

        log.debug("Event published successfully: {}", event.eventId());
    }
}
