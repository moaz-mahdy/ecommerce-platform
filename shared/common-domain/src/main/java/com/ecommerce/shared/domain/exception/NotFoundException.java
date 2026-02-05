package com.ecommerce.shared.domain.exception;

public class NotFoundException extends DomainException {

    public NotFoundException(String resourceType, String resourceId) {
        super(String.format("%s Not found: %s", resourceType, resourceId));
    }

    public NotFoundException(String message) {
        super(message);
    }
}
