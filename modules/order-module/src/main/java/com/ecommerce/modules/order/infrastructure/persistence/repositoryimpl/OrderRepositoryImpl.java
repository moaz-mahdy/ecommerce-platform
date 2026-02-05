package com.ecommerce.modules.order.infrastructure.persistence.repositoryimpl;

import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.model.OrderStatus;
import com.ecommerce.modules.order.domain.repository.OrderRepository;
import com.ecommerce.modules.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.modules.order.infrastructure.persistence.mapper.OrderEntityMapper;
import com.ecommerce.modules.order.infrastructure.persistence.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository jpaRepository;
    private final OrderEntityMapper entityMapper;

    @Override
    public Order save(Order order) {
        OrderEntity entity = entityMapper.toEntity(order);
        OrderEntity savedEntity = jpaRepository.save(entity);
        return entityMapper.toDomain(savedEntity);
    }

    @Override
    public Order update(Order order) {
        OrderEntity entity = entityMapper.toEntity(order);
        OrderEntity updatedEntity = jpaRepository.save(entity);
        return entityMapper.toDomain(updatedEntity);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jpaRepository.findById(id)
                .map(entityMapper::toDomain);
    }

    @Override
    public Optional<Order> findByOrderNumber(String orderNumber) {
        return jpaRepository.findByOrderNumber(orderNumber)
                .map(entityMapper::toDomain);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        List<OrderEntity> entities = jpaRepository.findByUserId(userId);
        return entityMapper.toDomainList(entities);
    }

    @Override
    public List<Order> findByUserIdAndStatus(Long userId, OrderStatus status) {
        List<OrderEntity> entities = jpaRepository.findByUserIdAndStatus(userId, status);
        return entityMapper.toDomainList(entities);
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        List<OrderEntity> entities = jpaRepository.findByStatus(status);
        return entityMapper.toDomainList(entities);
    }

    @Override
    public boolean existsByOrderNumber(String orderNumber) {
        return jpaRepository.existsByOrderNumber(orderNumber);
    }

    @Override
    public long countByUserId(Long userId) {
        return jpaRepository.countByUserId(userId);
    }

    @Override
    public void delete(Order order) {
        OrderEntity entity = entityMapper.toEntity(order);
        jpaRepository.delete(entity);
    }
}
