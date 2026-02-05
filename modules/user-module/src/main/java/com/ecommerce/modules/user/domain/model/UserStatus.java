package com.ecommerce.modules.user.domain.model;

public enum UserStatus {

    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED,
    BLOCKED;

    public boolean canLogin() {
        return this == ACTIVE;
    }

    public boolean isActive() {
        return this == ACTIVE;
    }
}
