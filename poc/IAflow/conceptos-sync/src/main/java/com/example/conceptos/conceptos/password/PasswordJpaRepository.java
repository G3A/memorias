package com.example.conceptos.conceptos.password;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PasswordJpaRepository extends JpaRepository<PasswordEntidad, UUID> {
    Optional<PasswordEntidad> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}