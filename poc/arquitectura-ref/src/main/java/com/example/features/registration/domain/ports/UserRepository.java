package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.model.User;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.model.Username;

import java.util.Optional;

/**
 * Puerto de salida para persistencia de usuarios.
 * El dominio define QUÉ necesita, la infraestructura define CÓMO.
 */
public interface UserRepository {
    
    /**
     * Guarda un usuario (crea o actualiza).
     */
    void save(User user);
    
    /**
     * Busca un usuario por ID.
     */
    Optional<User> findById(UserId id);
    
    /**
     * Busca un usuario por username.
     */
    Optional<User> findByUsername(Username username);
    
    /**
     * Busca un usuario por email.
     */
    Optional<User> findByEmail(Email email);
    
    /**
     * Verifica si existe un usuario con el username dado.
     */
    boolean existsByUsername(Username username);
    
    /**
     * Verifica si existe un usuario con el email dado.
     */
    boolean existsByEmail(Email email);
    
    /**
     * Elimina un usuario.
     */
    void delete(UserId id);
    
    /**
     * Cuenta el total de usuarios.
     */
    long count();
}