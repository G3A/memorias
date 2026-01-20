package co.g3a.wysiwid.integration;

import co.g3a.wysiwid.infrastructure.ConceptStore;
import co.g3a.wysiwid.infrastructure.SyncEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de INTEGRACIÓN: prueban el flujo completo incluyendo el Shell.
 * 
 * Estos tests verifican:
 * - Orquestación de múltiples concepts
 * - Persistencia de estado
 * - Compensaciones
 */
@DisplayName("Registration Flow")
class RegistrationFlowTest {
    
    private ConceptStore store;
    private SyncEngine engine;
    
    @BeforeEach
    void setUp() {
        store = new ConceptStore();
        engine = new SyncEngine(store);
    }
    
    @Test
    @DisplayName("registro exitoso persiste usuario y password")
    void successfulRegistration() {
        SyncEngine.Result result = engine.registerUser(
            "john_doe", "john@example.com", "SecurePass123"
        );
        
        assertThat(result.success()).isTrue();
        assertThat(result.userId()).isNotNull();
        
        // Verificar estado persistido
        assertThat(store.getUserState().hasUser(result.userId())).isTrue();
        assertThat(store.getPasswordState().hasPassword(result.userId())).isTrue();
    }
    
    @Test
    @DisplayName("password inválido compensa eliminando usuario")
    void invalidPasswordCompensates() {
        SyncEngine.Result result = engine.registerUser(
            "jane_doe", "jane@example.com", "weak"
        );
        
        assertThat(result.success()).isFalse();
        assertThat(result.error()).contains("8 characters");
        
        // Usuario no debe existir (fue compensado)
        assertThat(store.getUserState().hasUsername("jane_doe")).isFalse();
        assertThat(store.getUserState().count()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("username duplicado falla sin crear nada")
    void duplicateUsernameFails() {
        // Primer registro exitoso
        engine.registerUser("john_doe", "john@example.com", "SecurePass123");
        
        // Segundo registro con mismo username
        SyncEngine.Result result = engine.registerUser(
            "john_doe", "other@example.com", "AnotherPass123"
        );
        
        assertThat(result.success()).isFalse();
        assertThat(result.error()).isEqualTo("Username already exists");
        
        // Solo un usuario
        assertThat(store.getUserState().count()).isEqualTo(1);
    }
    
    @Test
    @DisplayName("después de compensación, username queda libre")
    void usernameFreedAfterCompensation() {
        // Intento fallido
        engine.registerUser("recyclable", "first@example.com", "weak");
        
        // Username debe estar libre
        assertThat(store.getUserState().hasUsername("recyclable")).isFalse();
        
        // Nuevo intento exitoso
        SyncEngine.Result result = engine.registerUser(
            "recyclable", "second@example.com", "StrongPass123"
        );
        
        assertThat(result.success()).isTrue();
    }
}