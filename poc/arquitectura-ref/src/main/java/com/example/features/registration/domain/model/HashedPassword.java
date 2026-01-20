package com.example.features.registration.domain.model;

import java.util.Objects;

/**
 * Value Object que representa una contraseña hasheada.
 */
public record HashedPassword(String hash, String salt) {
    
    public HashedPassword {
        Objects.requireNonNull(hash, "Hash cannot be null");
        Objects.requireNonNull(salt, "Salt cannot be null");
    }
    
    @Override
    public String toString() {
        return "HashedPassword[****]"; // No exponer hash
    }
}