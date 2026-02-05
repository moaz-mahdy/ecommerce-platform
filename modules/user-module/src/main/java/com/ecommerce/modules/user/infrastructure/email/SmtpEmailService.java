package com.ecommerce.modules.user.infrastructure.email;

import com.ecommerce.modules.user.application.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Profile("prod")
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public void sendVerificationEmail(String to, String name, String verificationToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Verify Your Account - E-Commerce Platform");
        message.setText("""
                Hello %s,

                Thank you for registering!

                Please verify your account using the link below:
                http://localhost:8080/ecommerce/api/auth/verify?token=%s

                This link is valid for 24 hours.
                """.formatted(name, verificationToken));

        mailSender.send(message);
    }

    @Override
    public void sendWelcomeEmail(String to, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Welcome - E-Commerce Platform");
        message.setText("""
                Hello %s,

                Your account has been successfully activated.
                You can now log in and start shopping.
                """.formatted(name));

        mailSender.send(message);
    }

    @Override
    public void sendPasswordResetEmail(String to, String name, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset Request");
        message.setText("""
                Hello %s,

                We received a request to reset your password.
                Reset Token: %s
                """.formatted(name, resetToken));

        mailSender.send(message);
    }
}
