package com.example.features.registration.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Password Value Object")
class PasswordTest {
    
    @Test
    @DisplayName("debe validar password completo correctamente")
    void shouldValidateCompletePassword() {
        Password password = Password.of("SecurePass123");
        
        assertThat(password.isValid()).isTrue();
        assertThat(password.validate()).isEmpty();
    }
    
    @Test
    @DisplayName("debe rechazar password corto")
    void shouldRejectShortPassword() {
        Password password = Password.of("Short1");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("8 characters"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin mayúsculas")
    void shouldRejectPasswordWithoutUppercase() {
        Password password = Password.of("lowercase123");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("uppercase"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin minúsculas")
    void shouldRejectPasswordWithoutLowercase() {
        Password password = Password.of("UPPERCASE123");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("lowercase"));
    }
    
    @Test
    @DisplayName("debe rechazar password sin dígitos")
    void shouldRejectPasswordWithoutDigits() {
        Password password = Password.of("NoDigitsHere");
        
        assertThat(password.isValid()).isFalse();
        assertThat(password.validate())
            .anyMatch(error -> error.contains("digit"));
    }
    
    @Test
    @DisplayName("debe retornar múltiples errores si aplican")
    void shouldReturnMultipleErrors() {
        Password password = Password.of("bad");
        
        List<String> errors = password.validate();
        
        assertThat(errors).hasSizeGreaterThan(1);
    }
    
    @Test
    @DisplayName("toString no debe exponer el password")
    void toStringShouldNotExposePassword() {
        Password password = Password.of("SecretPassword123");
        
        assertThat(password.toString())
            .doesNotContain("Secret")
            .contains("*");
    }
}