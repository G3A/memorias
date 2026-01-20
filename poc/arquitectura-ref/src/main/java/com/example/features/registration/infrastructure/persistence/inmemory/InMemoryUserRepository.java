package com.example.features.registration.infrastructure.persistence.inmemory;

import com.example.features.registration.domain.model.Email;
import com.example.features.registration.domain.model.User;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.model.Username;
import com.example.features.registration.domain.ports.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria para tests y desarrollo.
 */
public class InMemoryUserRepository implements UserRepository {
    
    private final Map<UserId, User> usersById = new ConcurrentHashMap<>();
    private final Map<Username, UserId> usersByUsername = new ConcurrentHashMap<>();
    private final Map<Email, UserId> usersByEmail = new ConcurrentHashMap<>();
    
    @Override
    public void save(User user) {
        // Limpiar índices antiguos si es una actualización
        User existing = usersById.get(user.getId());
        if (existing != null) {
            usersByUsername.remove(existing.getUsername());
            usersByEmail.remove(existing.getEmail());
        }
        
        // Guardar y actualizar índices
        usersById.put(user.getId(), user);
        usersByUsername.put(user.getUsername(), user.getId());
        usersByEmail.put(user.getEmail(), user.getId());
    }
    
    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(usersById.get(id));
    }
    
    @Override
    public Optional<User> findByUsername(Username username) {
        return Optional.ofNullable(usersByUsername.get(username))
            .flatMap(this::findById);
    }
    
    @Override
    public Optional<User> findByEmail(Email email) {
        return Optional.ofNullable(usersByEmail.get(email))
            .flatMap(this::findById);
    }
    
    @Override
    public boolean existsByUsername(Username username) {
        return usersByUsername.containsKey(username);
    }
    
    @Override
    public boolean existsByEmail(Email email) {
        return usersByEmail.containsKey(email);
    }
    
    @Override
    public void delete(UserId id) {
        User user = usersById.remove(id);
        if (user != null) {
            usersByUsername.remove(user.getUsername());
            usersByEmail.remove(user.getEmail());
        }
    }
    
    @Override
    public long count() {
        return usersById.size();
    }
    
    // Método para tests: limpiar todo
    public void clear() {
        usersById.clear();
        usersByUsername.clear();
        usersByEmail.clear();
    }
}