package com.example.features.registration.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object que representa un nombre de usuario válido.
 */
public record Username(String value) {
    
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 50;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");
    
    public Username {
        Objects.requireNonNull(value, "Username cannot be null");
        validate(value);
    }
    
    private static void validate(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        if (value.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                "Username must be at least " + MIN_LENGTH + " characters"
            );
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "Username cannot exceed " + MAX_LENGTH + " characters"
            );
        }
        if (!USERNAME_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Username can only contain letters, numbers, and underscores"
            );
        }
    }
    
    public static Username of(String value) {
        return new Username(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}