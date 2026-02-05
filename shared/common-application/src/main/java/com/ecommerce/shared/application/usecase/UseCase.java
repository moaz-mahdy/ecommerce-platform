package com.ecommerce.shared.application.usecase;

import org.springframework.stereotype.Service;

import java.lang.annotation.*;

@Target(ElementType.TYPE) // Can be applied to classes and interfaces
@Retention(RetentionPolicy.RUNTIME) // Retained at runtime
@Documented
@Service
public @interface UseCase {
}
