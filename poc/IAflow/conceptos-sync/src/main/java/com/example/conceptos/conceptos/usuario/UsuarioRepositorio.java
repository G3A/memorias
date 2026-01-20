package com.example.conceptos.conceptos.usuario;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepositorio {
    void guardar(UUID userId, String nombre, String email);
    Optional<Usuario> buscarPorId(UUID userId);
    Optional<Usuario> buscarPorEmail(String email);
    boolean existePorNombre(String nombre);
    boolean existePorEmail(String email);
    boolean existePorNombreExcluyendo(String nombre, UUID userId);
    boolean existePorEmailExcluyendo(String email, UUID userId);
}