package com.ecommerce.modules.user.domain.model;

public enum Role {

    CUSTOMER,
    VENDOR,
    ADMIN;

    public boolean isCustomer() {
        return this == CUSTOMER || this == VENDOR;
    }

    public boolean isVendor() {
        return this == VENDOR || this == ADMIN;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }
}
