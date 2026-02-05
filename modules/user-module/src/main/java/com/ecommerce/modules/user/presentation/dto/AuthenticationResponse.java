package com.ecommerce.modules.user.presentation.dto;

/**
 * Response بعد Login/Register
 */
public record AuthenticationResponse(
        String token,
        String tokenType,
        UserResponse user
) {

    public static AuthenticationResponse of(String token, UserResponse user) {
        return new AuthenticationResponse(token, "Bearer", user);
    }
}