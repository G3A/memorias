package com.example.features.registration.domain.services;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Servicio de dominio para hashear contraseñas.
 * 
 * Nota: En producción usar BCrypt, Argon2 o similar.
 * Esta implementación es simplificada para el ejemplo.
 */
public class PasswordHasher {
    
    private static final int SALT_LENGTH = 16;
    private final SecureRandom secureRandom;
    
    public PasswordHasher() {
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Hashea una contraseña generando un salt aleatorio.
     */
    public HashedPassword hash(Password password) {
        String salt = generateSalt();
        String hash = computeHash(password.value(), salt);
        return new HashedPassword(hash, salt);
    }
    
    /**
     * Verifica si una contraseña coincide con el hash almacenado.
     */
    public boolean verify(Password password, HashedPassword storedPassword) {
        String computedHash = computeHash(password.value(), storedPassword.salt());
        return constantTimeEquals(computedHash, storedPassword.hash());
    }
    
    private String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    private String computeHash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String toHash = password + salt;
            byte[] hash = md.digest(toHash.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
    
    /**
     * Comparación en tiempo constante para prevenir timing attacks.
     */
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}