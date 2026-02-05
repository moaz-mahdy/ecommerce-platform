package com.ecommerce.modules.user.application.usecase;

import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.mapper.UserMapper;
import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.repository.UserRepository;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class VerifyEmailUseCase {

    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;
    private final UserMapper userMapper;

    @Transactional
    public UserDto execute(String verificationToken) {
        log.info("Verifying email with token: {}...", verificationToken.substring(0, 8));

        User user = userRepository.findByVerificationToken(verificationToken)
                .orElseThrow(() -> new DomainException("Valid verification token is required"));

        user.verifyEmail(verificationToken);

        user = userRepository.save(user);

        eventPublisher.publishAll(user.getDomainEvents());
        user.clearDomainEvents();

        log.info("Email verified successfully for user: {}", user.getId());

        return userMapper.toDto(user);
    }
}
