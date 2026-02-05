package com.ecommerce.modules.order.application.usecase;

import com.ecommerce.modules.order.application.dto.OrderDto;
import com.ecommerce.modules.order.application.mapper.OrderMapper;
import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetOrdersByUserUseCase {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    public List<OrderDto> execute(Long userId) {
        log.debug("Getting orders for user: {}", userId);

        List<Order> orders = orderRepository.findByUserId(userId);

        log.debug("Found {} orders for user: {}", orders.size(), userId);

        return orderMapper.toDtoList(orders);
    }
}
