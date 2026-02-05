package com.ecommerce.modules.user.application.usecase;

import com.ecommerce.modules.user.application.dto.LoginCommand;
import com.ecommerce.modules.user.application.dto.AuthenticationResponse;
import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.mapper.UserMapper;
import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.repository.UserRepository;
import com.ecommerce.modules.user.infrastructure.security.JwtTokenProvider;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;

    @Transactional
    public AuthenticationResponse execute(LoginCommand command) {
        log.info("Login attempt for email: {}", command.email());

        Email email = new Email(command.email());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new DomainException("Invalid email or password"));

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email: {} - wrong password", command.email());
            throw new DomainException("Invalid email or password");
        }

        if (!user.getStatus().canLogin()) {
            log.warn("Failed login attempt for email: {} - account status: {}",
                    command.email(), user.getStatus());
            throw new DomainException("Account is not active. Current status: " + user.getStatus());
        }

        user.recordLogin();
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user);

        log.info("User logged in successfully: {}", user.getId());

        UserDto userDto = userMapper.toDto(user);
        return AuthenticationResponse.of(token, userDto);
    }
}
