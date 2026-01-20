package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.Email;

/**
 * Puerto de salida para envío de correos electrónicos.
 */
public interface EmailService {
    
    /**
     * Envía un correo de bienvenida al nuevo usuario.
     */
    void sendWelcomeEmail(Email to, String username);
    
    /**
     * Envía un correo de verificación de cuenta.
     */
    void sendVerificationEmail(Email to, String verificationToken);
    
    /**
     * Envía un correo de restablecimiento de contraseña.
     */
    void sendPasswordResetEmail(Email to, String resetToken);
}