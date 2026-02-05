package com.ecommerce.modules.order.domain.model;

import com.ecommerce.modules.order.domain.valueobject.OrderItemData;
import com.ecommerce.shared.domain.model.Entity;
import com.ecommerce.shared.domain.valueobject.Money;
import lombok.Getter;


@Getter
public class OrderItem extends Entity<Long> {

    private final Long productId;
    private final String productName;
    private final String sku;
    private int quantity;
    private final Money unitPrice;
    private Money totalPrice;

    private OrderItem(Long id, OrderItemData data) {
        super(id);
        this.productId = data.productId();
        this.productName = data.productName();
        this.sku = data.sku();
        this.quantity = data.quantity();
        this.unitPrice = data.unitPrice();
        this.totalPrice = data.totalPrice();
    }

    public static OrderItem create(OrderItemData data) {
        return new OrderItem(null, data);
    }

    public static OrderItem reconstruct(Long id, OrderItemData data) {
        return new OrderItem(id, data);
    }

    public void updateQuantity(int newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.quantity = newQuantity;
        this.totalPrice = this.unitPrice.multiply(newQuantity);
    }

    public OrderItemData getData() {
        return new OrderItemData(
                productId,
                productName,
                sku,
                quantity,
                unitPrice,
                totalPrice
        );
    }

    public Money calculateTotalPrice() {
        return unitPrice.multiply(quantity);
    }
}
