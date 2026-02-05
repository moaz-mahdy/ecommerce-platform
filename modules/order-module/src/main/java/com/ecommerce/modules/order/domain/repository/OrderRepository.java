package com.ecommerce.modules.order.domain.repository;

import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Order update(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByUserId(Long userId);

    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);

    List<Order> findByStatus(OrderStatus status);

    boolean existsByOrderNumber(String orderNumber);

    long countByUserId(Long userId);

    void delete(Order order);
}
