package com.example.features.registration.domain.services;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PasswordHasher Service")
class PasswordHasherTest {
    
    private PasswordHasher hasher;
    
    @BeforeEach
    void setUp() {
        hasher = new PasswordHasher();
    }
    
    @Test
    @DisplayName("debe hashear password correctamente")
    void shouldHashPassword() {
        Password password = Password.of("SecurePass123");
        
        HashedPassword hashed = hasher.hash(password);
        
        assertThat(hashed.hash()).isNotEmpty();
        assertThat(hashed.salt()).isNotEmpty();
        assertThat(hashed.hash()).isNotEqualTo(password.value());
    }
    
    @Test
    @DisplayName("debe verificar password correcto")
    void shouldVerifyCorrectPassword() {
        Password password = Password.of("SecurePass123");
        HashedPassword hashed = hasher.hash(password);
        
        boolean result = hasher.verify(password, hashed);
        
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("debe rechazar password incorrecto")
    void shouldRejectWrongPassword() {
        Password original = Password.of("SecurePass123");
        Password wrong = Password.of("WrongPass456");
        HashedPassword hashed = hasher.hash(original);
        
        boolean result = hasher.verify(wrong, hashed);
        
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("mismo password genera diferentes hashes")
    void samePasswordGeneratesDifferentHashes() {
        Password password = Password.of("SecurePass123");
        
        HashedPassword hash1 = hasher.hash(password);
        HashedPassword hash2 = hasher.hash(password);
        
        // Diferentes salts generan diferentes hashes
        assertThat(hash1.hash()).isNotEqualTo(hash2.hash());
        assertThat(hash1.salt()).isNotEqualTo(hash2.salt());
        
        // Pero ambos verifican correctamente
        assertThat(hasher.verify(password, hash1)).isTrue();
        assertThat(hasher.verify(password, hash2)).isTrue();
    }
}