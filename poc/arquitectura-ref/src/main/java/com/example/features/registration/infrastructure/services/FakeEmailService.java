package com.example.features.registration.infrastructure.services;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.ports.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación fake para tests.
 * Registra los emails "enviados" para verificación en tests.
 */
public class FakeEmailService implements EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(FakeEmailService.class);
    
    public record SentEmail(String type, Email to, String content) {}
    
    private final List<SentEmail> sentEmails = new ArrayList<>();
    
    @Override
    public void sendWelcomeEmail(Email to, String username) {
        SentEmail email = new SentEmail("WELCOME", to, "Welcome " + username);
        sentEmails.add(email);
        logger.debug("Fake email sent: WELCOME to {}", to);
    }
    
    @Override
    public void sendVerificationEmail(Email to, String verificationToken) {
        SentEmail email = new SentEmail("VERIFICATION", to, "Token: " + verificationToken);
        sentEmails.add(email);
        logger.debug("Fake email sent: VERIFICATION to {}", to);
    }
    
    @Override
    public void sendPasswordResetEmail(Email to, String resetToken) {
        SentEmail email = new SentEmail("PASSWORD_RESET", to, "Reset token: " + resetToken);
        sentEmails.add(email);
        logger.debug("Fake email sent: PASSWORD_RESET to {}", to);
    }
    
    // Métodos para verificación en tests
    
    public List<SentEmail> getSentEmails() {
        return List.copyOf(sentEmails);
    }
    
    public boolean wasEmailSent(String type, Email to) {
        return sentEmails.stream()
            .anyMatch(e -> e.type().equals(type) && e.to().equals(to));
    }
    
    public void clear() {
        sentEmails.clear();
    }
}