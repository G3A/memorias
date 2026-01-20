package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object que representa un email válido.
 * Encapsula las reglas de validación del dominio.
 */
public record Email(String value) {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    public Email {
        Objects.requireNonNull(value, "Email cannot be null");
        if (!isValid(value)) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
    }
    
    public static boolean isValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static Email of(String value) {
        return new Email(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}