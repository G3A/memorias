package com.example.features.registration.infrastructure.persistence.inmemory;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.ports.PasswordRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria para tests y desarrollo.
 */
public class InMemoryPasswordRepository implements PasswordRepository {
    
    private final Map<UserId, HashedPassword> passwords = new ConcurrentHashMap<>();
    
    @Override
    public void save(UserId userId, HashedPassword password) {
        passwords.put(userId, password);
    }
    
    @Override
    public Optional<HashedPassword> findByUserId(UserId userId) {
        return Optional.ofNullable(passwords.get(userId));
    }
    
    @Override
    public void delete(UserId userId) {
        passwords.remove(userId);
    }
    
    @Override
    public boolean existsByUserId(UserId userId) {
        return passwords.containsKey(userId);
    }
    
    public void clear() {
        passwords.clear();
    }
}