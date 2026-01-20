package com.example.conceptos.conceptos.password;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "passwords")
public class PasswordEntidad {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false)
    private String hash;

    protected PasswordEntidad() {}

    public PasswordEntidad(UUID id, UUID userId, String hash) {
        this.id = id;
        this.userId = userId;
        this.hash = hash;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getHash() { return hash; }
}