package com.ecommerce.modules.user.application.usecase;

import com.ecommerce.modules.user.application.dto.RegisterUserCommand;
import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.mapper.UserMapper;
import com.ecommerce.modules.user.application.service.EmailService;
import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.repository.UserRepository;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.valueobject.Email;
import com.ecommerce.shared.domain.valueobject.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j // to add logging capabilities
@UseCase
@RequiredArgsConstructor
public class RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EventPublisher eventPublisher;
    private final UserMapper userMapper;
    private final EmailService emailService;

    @Transactional
    public UserDto execute(RegisterUserCommand command) {
        log.info("Registering new user with email: {}", command.email());

        Email email = new Email(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new DomainException("Email is already in use: " + command.email());
        }

        String hashedPassword = passwordEncoder.encode(command.password());

        PhoneNumber phoneNumber = PhoneNumber.fromInternational(command.phoneNumber());

        User user = User.create(
                command.firstName(),
                command.lastName(),
                email,
                phoneNumber,
                hashedPassword,
                command.role()
        );

        String verificationToken = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(24, ChronoUnit.HOURS);
        user.setVerificationToken(verificationToken, expiresAt);

        user = userRepository.save(user);

        try {
            emailService.sendVerificationEmail(
                    user.getEmail().value(),
                    user.getFullName(),
                    verificationToken
            );
            log.info("Verification email sent to: {}", user.getEmail().value());
        } catch (Exception e) {
            log.error("Failed to send verification email", e);
        }
        eventPublisher.publishAll(user.getDomainEvents());
        user.clearDomainEvents();

        log.info("User registered successfully with ID: {}", user.getId());

        return userMapper.toDto(user);
    }
}
