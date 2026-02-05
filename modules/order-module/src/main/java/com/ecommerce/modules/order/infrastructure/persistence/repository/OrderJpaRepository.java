package com.ecommerce.modules.order.infrastructure.persistence.repository;

import com.ecommerce.modules.order.domain.model.OrderStatus;
import com.ecommerce.modules.order.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByOrderNumber(String orderNumber);

    @Query("SELECT o FROM OrderEntity o " + "LEFT JOIN FETCH o.items " + "WHERE o.userId = :userId " + "ORDER BY o.orderedAt DESC")
    List<OrderEntity> findByUserId(@Param("userId") Long userId);

    @Query("SELECT o FROM OrderEntity o " + "LEFT JOIN FETCH o.items " + "WHERE o.userId = :userId AND o.status = :status " + "ORDER BY o.orderedAt DESC")
    List<OrderEntity> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") OrderStatus status);

    @Query("SELECT o FROM OrderEntity o " + "LEFT JOIN FETCH o.items " + "WHERE o.status = :status " + "ORDER BY o.orderedAt DESC")
    List<OrderEntity> findByStatus(@Param("status") OrderStatus status);

    boolean existsByOrderNumber(String orderNumber);

    long countByUserId(Long userId);
}
