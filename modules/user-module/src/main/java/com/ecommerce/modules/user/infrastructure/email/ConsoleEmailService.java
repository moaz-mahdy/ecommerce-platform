package com.ecommerce.modules.user.infrastructure.email;

import com.ecommerce.modules.user.application.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("dev")
public class ConsoleEmailService implements EmailService {

    @Override
    public void sendVerificationEmail(String to, String name, String verificationToken) {
        log.info("=".repeat(80));
        log.info("VERIFICATION EMAIL");
        log.info("To: {}", to);
        log.info("Subject: Verify Your Account - E-Commerce Platform");
        log.info("");
        log.info("Hello {},", name);
        log.info("");
        log.info("Thank you for registering on our platform!");
        log.info("Please verify your account by clicking the link below:");
        log.info("");
        log.info("http://localhost:8080/ecommerce/api/auth/verify?token={}", verificationToken);
        log.info("");
        log.info("This link is valid for 24 hours.");
        log.info("=".repeat(80));
    }

    @Override
    public void sendWelcomeEmail(String to, String name) {
        log.info("=".repeat(80));
        log.info("WELCOME EMAIL");
        log.info("To: {}", to);
        log.info("Subject: Welcome - E-Commerce Platform");
        log.info("");
        log.info("Hello {},", name);
        log.info("");
        log.info("Your account has been successfully activated!");
        log.info("You can now log in and start shopping.");
        log.info("=".repeat(80));
    }

    @Override
    public void sendPasswordResetEmail(String to, String name, String resetToken) {
        log.info("=".repeat(80));
        log.info("PASSWORD RESET EMAIL");
        log.info("To: {}", to);
        log.info("Subject: Password Reset Request");
        log.info("");
        log.info("Hello {},", name);
        log.info("");
        log.info("We received a request to reset your password.");
        log.info("Reset Token: {}", resetToken);
        log.info("=".repeat(80));
    }
}
