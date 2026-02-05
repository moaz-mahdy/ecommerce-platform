package com.ecommerce.modules.user.application.eventhandler;

import com.ecommerce.modules.user.application.service.EmailService;
import com.ecommerce.modules.user.domain.event.UserVerifiedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventHandler {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserVerified(UserVerifiedEvent event) {
        log.info("User verified event received: {}", event.userId());

        try {
            emailService.sendWelcomeEmail(
                    event.email(),
                    extractNameFromEmail(event.email())
            );
            log.info("Welcome email sent to: {}", event.email());
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", event.email(), e);
        }
    }

    private String extractNameFromEmail(String email) {
        String localPart = email.substring(0, email.indexOf('@'));
        return localPart.substring(0, 1).toUpperCase() + localPart.substring(1);
    }
}
