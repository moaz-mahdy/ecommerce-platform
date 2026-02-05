package com.ecommerce.modules.order.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;
import com.ecommerce.shared.domain.valueobject.Money;


public record OrderItemData(
        Long productId,
        String productName,
        String sku,
        int quantity,
        Money unitPrice,
        Money totalPrice
) implements ValueObject {

    public OrderItemData {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice == null) {
            throw new IllegalArgumentException("Unit price is required");
        }
        if (totalPrice == null) {
            throw new IllegalArgumentException("Total price is required");
        }

        Money calculatedTotal = unitPrice.multiply(quantity);
        if (!totalPrice.equals(calculatedTotal)) {
            throw new IllegalArgumentException(
                    "Total price must equal unit price × quantity"
            );
        }

        productName = productName.trim();
        sku = sku.trim();
    }

    public static OrderItemData of(
            Long productId,
            String productName,
            String sku,
            int quantity,
            Money unitPrice
    ) {
        Money totalPrice = unitPrice.multiply(quantity);

        return new OrderItemData(
                productId,
                productName,
                sku,
                quantity,
                unitPrice,
                totalPrice
        );
    }

    public OrderItemData withQuantity(int newQuantity) {
        return OrderItemData.of(
                productId,
                productName,
                sku,
                newQuantity,
                unitPrice
        );
    }

    public OrderItemData withUnitPrice(Money newUnitPrice) {
        return OrderItemData.of(
                productId,
                productName,
                sku,
                quantity,
                newUnitPrice
        );
    }
}
