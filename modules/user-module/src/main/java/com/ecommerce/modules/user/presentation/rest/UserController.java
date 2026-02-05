package com.ecommerce.modules.user.presentation.rest;

import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.usecase.GetUserByIdUseCase;
import com.ecommerce.shared.infrastructure.dto.ApiResponse;
import com.ecommerce.modules.user.presentation.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j // to enable logging
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final GetUserByIdUseCase getUserByIdUseCase;

    @Operation(
            summary = "Get current user profile",
            description = "Get profile of the currently authenticated user"
    )
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        log.info("Get current user request: {}", userId);

        UserDto userDto = getUserByIdUseCase.execute(userId);
        UserResponse response = toUserResponse(userDto);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Get user by ID",
            description = "Get user profile by ID (Admin only)"
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable String id
    ) {
        log.info("Get user by ID request: {}", id);

        UserDto userDto = getUserByIdUseCase.execute(id);
        UserResponse response = toUserResponse(userDto);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    private UserResponse toUserResponse(UserDto dto) {
        return new UserResponse(
                dto.id(),
                dto.firstName(),
                dto.lastName(),
                dto.fullName(),
                dto.email(),
                dto.phoneNumber(),
                dto.roles(),
                dto.status(),
                dto.lastLoginAt()
        );
    }
}
