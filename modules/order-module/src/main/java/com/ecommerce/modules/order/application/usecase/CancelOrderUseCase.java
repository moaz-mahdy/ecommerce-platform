package com.ecommerce.modules.order.application.usecase;

import com.ecommerce.modules.order.application.dto.CancelOrderCommand;
import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.mapper.OrderMapper;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final EventPublisher eventPublisher;

    @Transactional
    public OrderDto execute(CancelOrderCommand command) {
        log.info("Cancelling order: {}", command.orderId());

        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new NotFoundException("Order", command.orderId().toString()));

        order.cancel(command.reason());

        order = orderRepository.update(order);

        log.info("Order cancelled successfully: {}", order.getOrderNumber());

        eventPublisher.publishAll(order.getDomainEvents());
        order.clearDomainEvents();

        return orderMapper.toDto(order);
    }
}
