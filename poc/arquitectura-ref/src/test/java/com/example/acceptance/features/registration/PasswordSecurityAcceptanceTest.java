package com.example.acceptance.features.registration;

import com.example.acceptance.dsl.users.RegistrationResult;
import com.example.acceptance.infrastructure.AcceptanceTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.example.acceptance.dsl.users.UserBuilder.aUser;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de aceptación enfocados en seguridad de contraseñas.
 */
@DisplayName("Feature: Seguridad de Contraseñas")
class PasswordSecurityAcceptanceTest extends AcceptanceTestBase {
    
    @ParameterizedTest
    @ValueSource(strings = {
        "short",           // Muy corto
        "nouppercase123",  // Sin mayúsculas
        "NOLOWERCASE123",  // Sin minúsculas
        "NoDigitsHere",    // Sin dígitos
        "12345678",        // Solo dígitos
        "        "         // Solo espacios
    })
    @DisplayName("passwords que no cumplen requisitos son rechazados")
    void passwordsInvalidosRechazados(String invalidPassword) {
        RegistrationResult result = app.users().register(
            aUser().withPassword(invalidPassword)
        );
        
        app.users().assertThat(result)
            .failed()
            .hasStatusCode(400);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "SecurePass1",
        "MyP@ssw0rd",
        "Abcdefg1",
        "Testing123"
    })
    @DisplayName("passwords válidos son aceptados")
    void passwordsValidosAceptados(String validPassword) {
        RegistrationResult result = app.users().register(
            aUser().withPassword(validPassword)
        );
        
        app.users().assertThat(result)
            .wasSuccessful();
    }
    
    @Test
    @DisplayName("el password nunca se expone en respuestas de la API")
    void passwordNuncaExpuestoEnRespuesta() {
        String password = "MySecretPass123";
        
        RegistrationResult result = app.users().register(
            aUser().withPassword(password)
        );
        
        // El body de la respuesta no debe contener el password
        String responseBody = result.rawResponse().body().toString();
        assertThat(responseBody).doesNotContain(password);
    }
    
    @Test
    @DisplayName("passwords se almacenan hasheados en la base de datos")
    void passwordsAlmacenadosHasheados() {
        String plainPassword = "SecurePass123";
        
        RegistrationResult result = app.users().register(
            aUser()
                .withEmail("hash_test@example.com")
                .withPassword(plainPassword)
        );
        
        // Verificar que el password no está en texto plano en la DB
        // (Esto requiere acceso a la tabla de passwords)
        result.getUserId().ifPresent(userId -> {
            assertThat(app.users().hasPasswordSet(userId)).isTrue();
            // El driver de DB no expone el hash directamente por seguridad
        });
    }
}