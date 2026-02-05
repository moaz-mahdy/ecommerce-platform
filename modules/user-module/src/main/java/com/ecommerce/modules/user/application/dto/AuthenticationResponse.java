package com.ecommerce.modules.user.application.dto;

public record AuthenticationResponse(
        String token,
        String tokenType,
        UserDto user
) {

    public static AuthenticationResponse of(String token, UserDto user) {
        return new AuthenticationResponse(token, "Bearer", user);
    }
}