package com.example.features.registration.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity que representa un usuario del sistema.
 * Aggregate Root del bounded context de Registration.
 */
public class User {
    
    private final UserId id;
    private Username username;
    private Email email;
    private final Instant createdAt;
    private Instant updatedAt;
    
    private User(UserId id, Username username, Email email, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }
    
    public static User create(UserId id, Username username, Email email) {
        return new User(id, username, email, Instant.now());
    }
    
    // Para reconstruir desde persistencia
    public static User reconstitute(
            UserId id, 
            Username username, 
            Email email, 
            Instant createdAt, 
            Instant updatedAt) {
        User user = new User(id, username, email, createdAt);
        user.updatedAt = updatedAt;
        return user;
    }
    
    public void changeUsername(Username newUsername) {
        this.username = Objects.requireNonNull(newUsername);
        this.updatedAt = Instant.now();
    }
    
    public void changeEmail(Email newEmail) {
        this.email = Objects.requireNonNull(newEmail);
        this.updatedAt = Instant.now();
    }
    
    // Getters
    public UserId getId() { return id; }
    public Username getUsername() { return username; }
    public Email getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}