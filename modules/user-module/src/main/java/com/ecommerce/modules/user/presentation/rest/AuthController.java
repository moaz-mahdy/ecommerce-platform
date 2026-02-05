package com.ecommerce.modules.user.presentation.rest;

import com.ecommerce.modules.user.application.dto.LoginCommand;
import com.ecommerce.modules.user.application.dto.RegisterUserCommand;
import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.usecase.LoginUseCase;
import com.ecommerce.modules.user.application.usecase.RegisterUserUseCase;
import com.ecommerce.modules.user.application.usecase.VerifyEmailUseCase;
import com.ecommerce.modules.user.presentation.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication APIs")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final VerifyEmailUseCase verifyEmailUseCase;

    @Operation(
            summary = "Register new user",
            description = "Create a new user account. Email verification required before login."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input or email already exists"
            )
    })
    @PostMapping("/register")
    public ResponseEntity<com.ecommerce.shared.infrastructure.dto.ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterUserRequest request
    ) {
        log.info("Registration request received for email: {}", request.email());

        RegisterUserCommand command = new RegisterUserCommand(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber(),
                request.password(),
                request.role()
        );

        UserDto userDto = registerUserUseCase.execute(command);

        UserResponse response = toUserResponse(userDto);

        log.info("User registered successfully: {}", userDto.id());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(com.ecommerce.shared.infrastructure.dto.ApiResponse.success("An email verification link has been sent to your email address. Please verify your email to activate your account.", response));
    }

    @Operation(
            summary = "Login",
            description = "Authenticate user and get JWT token"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Login successful",
                    content = @Content(schema = @Schema(implementation = AuthenticationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid credentials or account not verified"
            )
    })
    @PostMapping("/login")
    public ResponseEntity<com.ecommerce.shared.infrastructure.dto.ApiResponse<AuthenticationResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        log.info("Login request received for email: {}", request.email());

        LoginCommand command = new LoginCommand(
                request.email(),
                request.password()
        );

        com.ecommerce.modules.user.application.dto.AuthenticationResponse authResponse =
                loginUseCase.execute(command);

        UserResponse userResponse = toUserResponse(authResponse.user());
        AuthenticationResponse response = AuthenticationResponse.of(
                authResponse.token(),
                userResponse
        );

        log.info("User logged in successfully: {}", authResponse.user().id());

        return ResponseEntity.ok(com.ecommerce.shared.infrastructure.dto.ApiResponse.success(response));
    }

    @Operation(
            summary = "Verify email",
            description = "Verify user email address using token sent to email"
    )
    @GetMapping("/verify")
    public ResponseEntity<com.ecommerce.shared.infrastructure.dto.ApiResponse<UserResponse>> verifyEmail(
            @RequestParam String token
    ) {
        log.info("Email verification request received");

        UserDto userDto = verifyEmailUseCase.execute(token);

        UserResponse response = toUserResponse(userDto);

        log.info("Email verified successfully for user: {}", userDto.id());

        return ResponseEntity.ok(
                com.ecommerce.shared.infrastructure.dto.ApiResponse.success("Email verified successfully.", response)
        );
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