package com.example.features.registration.infrastructure.services;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.ports.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Implementación real usando SMTP.
 */
@Service
public class SmtpEmailService implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(SmtpEmailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public SmtpEmailService(JavaMailSender mailSender, String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Override
    public void sendWelcomeEmail(Email to, String username) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Welcome to Our Platform!");
        message.setText("Hello " + username + ",\n\nWelcome to our platform!");

        try {
            mailSender.send(message);
            logger.info("Welcome email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send welcome email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendVerificationEmail(Email to, String verificationToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Verify Your Email");
        message.setText("Click here to verify: https://example.com/verify?token=" + verificationToken);

        try {
            mailSender.send(message);
            logger.info("Verification email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send verification email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendPasswordResetEmail(Email to, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to.value());
        message.setSubject("Password Reset Request");
        message.setText("Click here to reset: https://example.com/reset?token=" + resetToken);

        try {
            mailSender.send(message);
            logger.info("Password reset email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
