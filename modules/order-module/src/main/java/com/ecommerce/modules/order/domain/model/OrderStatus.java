package com.ecommerce.modules.order.domain.model;

public enum OrderStatus {

    PENDING,
    CONFIRMED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    FAILED;

    public boolean canBeCancelled() {
        return this == PENDING || this == CONFIRMED || this == PAID;
    }

    public boolean canBeShipped() {
        return this == PAID;
    }

    public boolean isCompleted() {
        return this == DELIVERED || this == CANCELLED || this == FAILED;
    }
}
