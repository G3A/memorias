package com.example.conceptos.conceptos.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

interface UsuarioJpaRepository extends JpaRepository<UsuarioEntidad, UUID> {
    Optional<UsuarioEntidad> findByEmail(String email);
    boolean existsByNombre(String nombre);
    boolean existsByEmail(String email);
    boolean existsByNombreAndIdNot(String nombre, UUID id);
    boolean existsByEmailAndIdNot(String email, UUID id);
}

@Repository
public class UsuarioAdaptadorJpa implements UsuarioRepositorio {

    private final UsuarioJpaRepository jpa;

    public UsuarioAdaptadorJpa(UsuarioJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(UUID userId, String nombre, String email) {
        jpa.save(new UsuarioEntidad(userId, nombre, email));
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID userId) {
        return jpa.findById(userId)
            .map(e -> new Usuario(e.getId(), e.getNombre(), e.getEmail()));
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return jpa.findByEmail(email)
            .map(e -> new Usuario(e.getId(), e.getNombre(), e.getEmail()));
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return jpa.existsByNombre(nombre);
    }

    @Override
    public boolean existePorEmail(String email) {
        return jpa.existsByEmail(email);
    }

    @Override
    public boolean existePorNombreExcluyendo(String nombre, UUID userId) {
        return jpa.existsByNombreAndIdNot(nombre, userId);
    }

    @Override
    public boolean existePorEmailExcluyendo(String email, UUID userId) {
        return jpa.existsByEmailAndIdNot(email, userId);
    }
}