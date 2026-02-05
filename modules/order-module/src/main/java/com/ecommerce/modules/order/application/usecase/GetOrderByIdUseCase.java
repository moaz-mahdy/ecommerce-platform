package com.ecommerce.modules.order.application.usecase;

import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.mapper.OrderMapper;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetOrderByIdUseCase {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    public OrderDto execute(Long orderId) {
        log.debug("Getting order by ID: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order", orderId.toString()));

        return orderMapper.toDto(order);
    }
}
