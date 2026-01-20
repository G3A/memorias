package com.example.features.registration.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Email Value Object")
class EmailTest {
    
    @Test
    @DisplayName("debe crear email válido")
    void shouldCreateValidEmail() {
        Email email = Email.of("user@example.com");
        
        assertThat(email.value()).isEqualTo("user@example.com");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "user@example.com",
        "user.name@example.com",
        "user+tag@example.co.uk",
        "user123@sub.example.org"
    })
    @DisplayName("debe aceptar emails válidos")
    void shouldAcceptValidEmails(String validEmail) {
        assertThatCode(() -> Email.of(validEmail))
            .doesNotThrowAnyException();
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "invalid",
        "invalid@",
        "@example.com",
        "user@.com",
        "user@example",
        ""
    })
    @DisplayName("debe rechazar emails inválidos")
    void shouldRejectInvalidEmails(String invalidEmail) {
        assertThatThrownBy(() -> Email.of(invalidEmail))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid email");
    }
    
    @Test
    @DisplayName("debe rechazar email nulo")
    void shouldRejectNullEmail() {
        assertThatThrownBy(() -> Email.of(null))
            .isInstanceOf(NullPointerException.class);
    }
    
    @Test
    @DisplayName("emails iguales deben ser iguales")
    void equalEmailsShouldBeEqual() {
        Email email1 = Email.of("user@example.com");
        Email email2 = Email.of("user@example.com");
        
        assertThat(email1).isEqualTo(email2);
        assertThat(email1.hashCode()).isEqualTo(email2.hashCode());
    }
}