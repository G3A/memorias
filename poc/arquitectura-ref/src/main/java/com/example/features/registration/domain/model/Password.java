package com.example.features.registration.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Value Object que representa una contraseña en texto plano (antes de hashear).
 * Encapsula las reglas de validación de seguridad.
 */
public record Password(String value) {
    
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;
    
    public Password {
        Objects.requireNonNull(value, "Password cannot be null");
    }
    
    /**
     * Valida la contraseña y retorna lista de errores (vacía si es válida).
     */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        
        if (value.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters");
        }
        if (value.length() > MAX_LENGTH) {
            errors.add("Password cannot exceed " + MAX_LENGTH + " characters");
        }
        if (!value.chars().anyMatch(Character::isUpperCase)) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (!value.chars().anyMatch(Character::isLowerCase)) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (!value.chars().anyMatch(Character::isDigit)) {
            errors.add("Password must contain at least one digit");
        }
        
        return errors;
    }
    
    public boolean isValid() {
        return validate().isEmpty();
    }
    
    public static Password of(String value) {
        return new Password(value);
    }
    
    @Override
    public String toString() {
        return "********"; // Nunca exponer el password en logs
    }
}