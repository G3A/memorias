package com.example.features.registration.domain.ports;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.UserId;

import java.util.Optional;

/**
 * Puerto de salida para persistencia de contraseñas.
 */
public interface PasswordRepository {
    
    /**
     * Guarda la contraseña hasheada de un usuario.
     */
    void save(UserId userId, HashedPassword password);
    
    /**
     * Obtiene la contraseña hasheada de un usuario.
     */
    Optional<HashedPassword> findByUserId(UserId userId);
    
    /**
     * Elimina la contraseña de un usuario.
     */
    void delete(UserId userId);
    
    /**
     * Verifica si existe contraseña para el usuario.
     */
    boolean existsByUserId(UserId userId);
}