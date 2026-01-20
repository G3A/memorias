package com.example.conceptos.conceptos.password;

import java.util.Optional;
import java.util.UUID;

public interface PasswordRepositorio {
    void guardar(UUID passwordId, UUID userId, String hash);
    Optional<String> buscarHashPorUsuario(UUID userId);
    boolean existeParaUsuario(UUID userId);
}