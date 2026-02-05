package com.ecommerce.modules.order.application.eventhandler;

import com.ecommerce.modules.order.domain.event.OrderPaymentCompletedEvent;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPaymentCompletedEventHandler {

    private final OrderRepository orderRepository;

    @EventListener
    @Transactional
    public void handle(OrderPaymentCompletedEvent event) {
        log.info("Handling OrderPaymentCompletedEvent for order: {}", event.orderNumber());

        try {
            Order order = orderRepository.findById(event.orderId())
                    .orElseThrow(() -> new NotFoundException("Order", event.orderId().toString()));

            order.markAsPaid();

            orderRepository.update(order);

            log.info("Order marked as PAID: {}", event.orderNumber());

        } catch (Exception e) {
            log.error("Failed to handle payment completed event for order: {}",
                    event.orderNumber(), e);
            throw e;
        }
    }
}
