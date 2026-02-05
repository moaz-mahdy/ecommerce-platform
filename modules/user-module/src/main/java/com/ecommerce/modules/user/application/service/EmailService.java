package com.ecommerce.modules.user.application.service;

public interface EmailService {
    void sendVerificationEmail(String to, String name, String verificationToken);
    void sendWelcomeEmail(String to, String name);
    void sendPasswordResetEmail(String to, String name, String resetToken);
}
