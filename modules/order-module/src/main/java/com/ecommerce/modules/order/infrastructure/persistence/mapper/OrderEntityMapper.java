package com.ecommerce.modules.order.infrastructure.persistence.mapper;

import com.ecommerce.modules.order.domain.model.Order;
import com.ecommerce.modules.order.domain.model.OrderItem;
import com.ecommerce.modules.order.domain.valueobject.OrderItemData;
import com.ecommerce.modules.order.domain.valueobject.ShippingAddress;
import com.ecommerce.modules.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.modules.order.infrastructure.persistence.entity.OrderItemEntity;
import com.ecommerce.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

@Component
public class OrderEntityMapper {

    public OrderEntity toEntity(Order order) {
        if (order == null) {
            return null;
        }

        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId().toString());
        entity.setUserId(order.getUserId());
        entity.setOrderNumber(order.getOrderNumber());
        entity.setStatus(order.getStatus());
        ShippingAddress address = order.getShippingAddress();
        entity.setShippingFullName(address.fullName());
        entity.setShippingPhoneNumber(address.phoneNumber());
        entity.setShippingStreetAddress(address.streetAddress());
        entity.setShippingCity(address.city());
        entity.setShippingState(address.state());
        entity.setShippingPostalCode(address.postalCode());
        entity.setShippingCountry(address.country());
        entity.setTotalAmount(order.getTotalAmount().amount());
        entity.setCurrency(order.getTotalAmount().currency().getCurrencyCode());
        entity.setOrderedAt(order.getOrderedAt());
        entity.setConfirmedAt(order.getConfirmedAt());
        entity.setShippedAt(order.getShippedAt());
        entity.setDeliveredAt(order.getDeliveredAt());
        entity.setCancelledAt(order.getCancelledAt());
        entity.setCancellationReason(order.getCancellationReason());

        if (order.getItems() != null) {
            order.getItems().forEach(item -> {
                OrderItemEntity itemEntity = toItemEntity(item);
                entity.addItem(itemEntity);
            });
        }

        return entity;
    }

    public Order toDomain(OrderEntity entity) {
        if (entity == null) {
            return null;
        }

        ShippingAddress shippingAddress = ShippingAddress.complete(
                entity.getShippingFullName(),
                entity.getShippingPhoneNumber(),
                entity.getShippingStreetAddress(),
                entity.getShippingCity(),
                entity.getShippingState(),
                entity.getShippingPostalCode(),
                entity.getShippingCountry()
        );

        Money totalAmount = new Money(
                entity.getTotalAmount(),
                Currency.getInstance(entity.getCurrency())
        );

        List<OrderItem> items = entity.getItems().stream()
                .map(this::toItemDomain)
                .toList();

        return Order.reconstruct(
                Long.valueOf(entity.getId()),
                entity.getUserId(),
                entity.getOrderNumber(),
                items,
                shippingAddress,
                entity.getStatus(),
                totalAmount,
                entity.getOrderedAt(),
                entity.getConfirmedAt(),
                entity.getShippedAt(),
                entity.getDeliveredAt(),
                entity.getCancelledAt(),
                entity.getCancellationReason()
        );
    }

    public List<Order> toDomainList(List<OrderEntity> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }
        return entities.stream()
                .map(this::toDomain)
                .toList();
    }

    private OrderItemEntity toItemEntity(OrderItem item) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.setId(String.valueOf(item.getId()));
        entity.setProductId(item.getProductId());
        entity.setProductName(item.getProductName());
        entity.setSku(item.getSku());
        entity.setQuantity(item.getQuantity());
        entity.setUnitPrice(item.getUnitPrice().amount());
        entity.setTotalPrice(item.getTotalPrice().amount());
        entity.setCurrency(item.getUnitPrice().currency().getCurrencyCode());

        return entity;
    }

    private OrderItem toItemDomain(OrderItemEntity entity) {
        Money unitPrice = new Money(
                entity.getUnitPrice(),
                Currency.getInstance(entity.getCurrency())
        );

        OrderItemData itemData = OrderItemData.of(
                entity.getProductId(),
                entity.getProductName(),
                entity.getSku(),
                entity.getQuantity(),
                unitPrice
        );

        return OrderItem.reconstruct(Long.valueOf(entity.getId()), itemData);
    }
}