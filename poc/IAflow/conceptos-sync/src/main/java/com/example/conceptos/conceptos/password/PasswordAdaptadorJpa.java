package com.example.conceptos.conceptos.password;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PasswordAdaptadorJpa implements PasswordRepositorio {

    private final PasswordJpaRepository jpa;

    public PasswordAdaptadorJpa(PasswordJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(UUID passwordId, UUID userId, String hash) {
        jpa.save(new PasswordEntidad(passwordId, userId, hash));
    }

    @Override
    public Optional<String> buscarHashPorUsuario(UUID userId) {
        return jpa.findByUserId(userId).map(PasswordEntidad::getHash);
    }

    @Override
    public boolean existeParaUsuario(UUID userId) {
        return jpa.existsByUserId(userId);
    }
}