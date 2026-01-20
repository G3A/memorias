package com.example.acceptance.dsl.users;

import com.example.acceptance.drivers.email.EmailDriver;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Assertions fluidas para verificar resultados de operaciones de usuario.
 * 
 * Uso:
 *   app.users().assertThat(result)
 *       .wasSuccessful()
 *       .userExistsInDatabase()
 *       .passwordWasSet()
 *       .welcomeEmailWasSent();
 */
public class UserAssertions {
    
    private final RegistrationResult result;
    private final UserDsl userDsl;
    private final EmailDriver emailDriver;
    
    public UserAssertions(RegistrationResult result, UserDsl userDsl, EmailDriver emailDriver) {
        this.result = result;
        this.userDsl = userDsl;
        this.emailDriver = emailDriver;
    }
    
    /**
     * Verifica que el registro fue exitoso.
     */
    public UserAssertions wasSuccessful() {
        assertThat(result.wasSuccessful())
            .as("Registration should be successful")
            .isTrue();
        return this;
    }
    
    /**
     * Verifica que el registro falló.
     */
    public UserAssertions failed() {
        assertThat(result.failed())
            .as("Registration should have failed")
            .isTrue();
        return this;
    }
    
    /**
     * Verifica que el registro falló con un mensaje específico.
     */
    public UserAssertions failedWithMessage(String expectedMessage) {
        failed();
        assertThat(result.getError())
            .as("Error message should contain: %s", expectedMessage)
            .hasValueSatisfying(error -> 
                assertThat(error).contains(expectedMessage)
            );
        return this;
    }
    
    /**
     * Verifica que el usuario existe en la base de datos.
     */
    public UserAssertions userExistsInDatabase() {
        result.getUserId().ifPresentOrElse(
            userId -> assertThat(userDsl.exists(userId))
                .as("User %s should exist in database", userId)
                .isTrue(),
            () -> assertThat(userDsl.existsWithEmail(result.getEmail()))
                .as("User with email %s should exist", result.getEmail())
                .isTrue()
        );
        return this;
    }
    
    /**
     * Verifica que el usuario NO existe en la base de datos.
     */
    public UserAssertions userDoesNotExistInDatabase() {
        assertThat(userDsl.existsWithUsername(result.getUsername()))
            .as("User %s should NOT exist in database", result.getUsername())
            .isFalse();
        return this;
    }
    
    /**
     * Verifica que la contraseña fue establecida.
     */
    public UserAssertions passwordWasSet() {
        result.getUserId().ifPresent(userId -> 
            assertThat(userDsl.hasPasswordSet(userId))
                .as("Password should be set for user %s", userId)
                .isTrue()
        );
        return this;
    }
    
    /**
     * Verifica que se envió el email de bienvenida.
     */
    public UserAssertions welcomeEmailWasSent() {
        assertThat(emailDriver.wasEmailSentTo(result.getEmail()))
            .as("Welcome email should be sent to %s", result.getEmail())
            .isTrue();
        return this;
    }
    
    /**
     * Verifica que se envió un email con asunto específico.
     */
    public UserAssertions emailWasSentWithSubject(String subjectContains) {
        assertThat(emailDriver.wasEmailSentWithSubject(result.getEmail(), subjectContains))
            .as("Email with subject containing '%s' should be sent", subjectContains)
            .isTrue();
        return this;
    }
    
    /**
     * Verifica el código de estado HTTP.
     */
    public UserAssertions hasStatusCode(int expectedStatusCode) {
        assertThat(result.statusCode())
            .as("Status code should be %d", expectedStatusCode)
            .isEqualTo(expectedStatusCode);
        return this;
    }
    
    /**
     * Retorna el resultado para más verificaciones manuales.
     */
    public RegistrationResult andReturn() {
        return result;
    }
}