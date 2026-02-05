package com.ecommerce.modules.order.domain.model;

import com.ecommerce.modules.order.domain.event.OrderCancelledEvent;
import com.ecommerce.modules.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.modules.order.domain.event.OrderPlacedEvent;
import com.ecommerce.modules.order.domain.event.OrderShippedEvent;
import com.ecommerce.modules.order.domain.valueobject.OrderItemData;
import com.ecommerce.modules.order.domain.valueobject.ShippingAddress;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.model.AggregateRoot;
import com.ecommerce.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;

@Getter
public class Order extends AggregateRoot<Long> {

    private final Long userId;
    private final String orderNumber;
    private final List<OrderItem> items;
    private final ShippingAddress shippingAddress;

    private OrderStatus status;
    private Money totalAmount;
    private LocalDateTime orderedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;

    private Order(
            Long id,
            Long userId,
            String orderNumber,
            List<OrderItem> items,
            ShippingAddress shippingAddress,
            OrderStatus status,
            Money totalAmount,
            LocalDateTime orderedAt
    ) {
        super(id);
        this.userId = userId;
        this.orderNumber = orderNumber;
        this.items = new ArrayList<>(items);
        this.shippingAddress = shippingAddress;
        this.status = status;
        this.totalAmount = totalAmount;
        this.orderedAt = orderedAt;
    }

    public static Order create(
            Long userId,
            String orderNumber,
            List<OrderItemData> itemsData,
            ShippingAddress shippingAddress
    ) {
        if (userId == null || userId <= 0) {
            throw new DomainException("User ID is required");
        }
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new DomainException("Order number is required");
        }
        if (itemsData == null || itemsData.isEmpty()) {
            throw new DomainException("Order must have at least one item");
        }
        if (shippingAddress == null) {
            throw new DomainException("Shipping address is required");
        }

        List<OrderItem> items = itemsData.stream()
                .map(OrderItem::create)
                .toList();

        Money totalAmount = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(Money.zero(Currency.getInstance("EGP")), Money::add);

        Order order = new Order(
                null,
                userId,
                orderNumber,
                items,
                shippingAddress,
                OrderStatus.PENDING,
                totalAmount,
                LocalDateTime.now()
        );

        order.registerEvent(new OrderPlacedEvent(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getItems().stream()
                        .map(item -> new OrderPlacedEvent.OrderItemInfo(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList()
        ));

        return order;
    }

    public static Order reconstruct(
            Long id,
            Long userId,
            String orderNumber,
            List<OrderItem> items,
            ShippingAddress shippingAddress,
            OrderStatus status,
            Money totalAmount,
            LocalDateTime orderedAt,
            LocalDateTime confirmedAt,
            LocalDateTime shippedAt,
            LocalDateTime deliveredAt,
            LocalDateTime cancelledAt,
            String cancellationReason
    ) {
        Order order = new Order(
                id,
                userId,
                orderNumber,
                items,
                shippingAddress,
                status,
                totalAmount,
                orderedAt
        );

        order.confirmedAt = confirmedAt;
        order.shippedAt = shippedAt;
        order.deliveredAt = deliveredAt;
        order.cancelledAt = cancelledAt;
        order.cancellationReason = cancellationReason;

        return order;
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new DomainException("Only pending orders can be confirmed");
        }

        this.status = OrderStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();

        registerEvent(new OrderConfirmedEvent(
                this.getId(),
                this.orderNumber,
                this.userId
        ));
    }

    public void markAsPaid() {
        if (status != OrderStatus.CONFIRMED) {
            throw new DomainException("Only confirmed orders can be paid");
        }

        this.status = OrderStatus.PAID;
    }

    public void ship() {
        if (!status.canBeShipped()) {
            throw new DomainException("Order cannot be shipped in current status: " + status);
        }

        this.status = OrderStatus.SHIPPED;
        this.shippedAt = LocalDateTime.now();

        registerEvent(new OrderShippedEvent(
                this.getId(),
                this.orderNumber,
                this.userId,
                this.shippingAddress
        ));
    }

    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new DomainException("Only shipped orders can be delivered");
        }

        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    public void cancel(String reason) {
        if (!status.canBeCancelled()) {
            throw new DomainException("Order cannot be cancelled in current status: " + status);
        }

        if (reason == null || reason.isBlank()) {
            throw new DomainException("Cancellation reason is required");
        }

        this.status = OrderStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;

        registerEvent(new OrderCancelledEvent(
                this.getId(),
                this.orderNumber,
                this.userId,
                reason,
                this.items.stream()
                        .map(item -> new OrderCancelledEvent.OrderItemInfo(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList()
        ));
    }

    public void markAsFailed(String reason) {
        this.status = OrderStatus.FAILED;
        this.cancellationReason = reason;
    }

    public void addItem(OrderItemData itemData) {
        if (status != OrderStatus.PENDING) {
            throw new DomainException("Cannot modify confirmed order");
        }

        OrderItem item = OrderItem.create(itemData);
        this.items.add(item);
        recalculateTotalAmount();
    }

    public void removeItem(Long itemId) {
        if (status != OrderStatus.PENDING) {
            throw new DomainException("Cannot modify confirmed order");
        }

        boolean removed = this.items.removeIf(item -> item.getId().equals(itemId));

        if (!removed) {
            throw new DomainException("Item not found: " + itemId);
        }

        if (this.items.isEmpty()) {
            throw new DomainException("Order must have at least one item");
        }

        recalculateTotalAmount();
    }

    public void updateItemQuantity(Long itemId, int newQuantity) {
        if (status != OrderStatus.PENDING) {
            throw new DomainException("Cannot modify confirmed order");
        }

        OrderItem item = items.stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new DomainException("Item not found: " + itemId));

        item.updateQuantity(newQuantity);
        recalculateTotalAmount();
    }

    private void recalculateTotalAmount() {
        this.totalAmount = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(Money.zero(Currency.getInstance("EGP")), Money::add);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getItemsCount() {
        return items.size();
    }

    public int getTotalQuantity() {
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }
}
