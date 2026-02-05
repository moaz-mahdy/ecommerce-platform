package com.ecommerce.modules.user.application.dto;

import com.ecommerce.modules.user.domain.model.Role;
import com.ecommerce.modules.user.domain.model.UserStatus;

import java.time.Instant;
import java.util.Set;

public record UserDto(
        String id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phoneNumber,
        Set<Role> roles,
        UserStatus status,
        Instant lastLoginAt,
        Instant createdAt
) {
}