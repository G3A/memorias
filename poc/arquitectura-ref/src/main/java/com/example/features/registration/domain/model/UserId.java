package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object que representa el identificador único de un usuario.
 */
public record UserId(UUID value) {
    
    public UserId {
        Objects.requireNonNull(value, "UserId cannot be null");
    }
    
    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }
    
    public static UserId from(String value) {
        return new UserId(UUID.fromString(value));
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
}