package com.example.acceptance.dsl.users;

import com.example.acceptance.drivers.database.DatabaseDriver;
import com.example.acceptance.drivers.email.EmailDriver;
import com.example.acceptance.drivers.http.HttpResponse;
import com.example.acceptance.drivers.http.RestApiDriver;

import java.util.UUID;

/**
 * DSL para operaciones relacionadas con usuarios.
 * 
 * Proporciona una API fluida que abstrae los detalles técnicos
 * y usa vocabulario del dominio de negocio.
 */
public class UserDsl {
    
    private final RestApiDriver restApiDriver;
    private final DatabaseDriver databaseDriver;
    private final EmailDriver emailDriver;
    
    public UserDsl(
            RestApiDriver restApiDriver, 
            DatabaseDriver databaseDriver,
            EmailDriver emailDriver) {
        this.restApiDriver = restApiDriver;
        this.databaseDriver = databaseDriver;
        this.emailDriver = emailDriver;
    }
    
    // === Operaciones ===
    
    /**
     * Registra un nuevo usuario.
     */
    public RegistrationResult register(UserBuilder userBuilder) {
        HttpResponse response = restApiDriver.post("/users", userBuilder.toRequestBody());
        return new RegistrationResult(response, userBuilder);
    }
    
    /**
     * Atajo: registra un usuario con valores por defecto.
     */
    public RegistrationResult registerNewUser() {
        return register(UserBuilder.aUser());
    }
    
    /**
     * Registra un usuario y espera a que se envíe el email de bienvenida.
     */
    public RegistrationResult registerAndWaitForWelcomeEmail(UserBuilder userBuilder) {
        RegistrationResult result = register(userBuilder);
        
        if (result.wasSuccessful()) {
            emailDriver.waitForEmailTo(userBuilder.getEmail());
        }
        
        return result;
    }
    
    // === Verificaciones de estado ===
    
    /**
     * Verifica si un usuario existe en la base de datos.
     */
    public boolean exists(UUID userId) {
        return databaseDriver.userExists(userId);
    }
    
    /**
     * Verifica si existe un usuario con el username dado.
     */
    public boolean existsWithUsername(String username) {
        return databaseDriver.userExistsByUsername(username);
    }
    
    /**
     * Verifica si existe un usuario con el email dado.
     */
    public boolean existsWithEmail(String email) {
        return databaseDriver.userExistsByEmail(email);
    }
    
    /**
     * Verifica si se ha establecido una contraseña para el usuario.
     */
    public boolean hasPasswordSet(UUID userId) {
        return databaseDriver.passwordExistsForUser(userId);
    }
    
    /**
     * Cuenta el total de usuarios en el sistema.
     */
    public long count() {
        return databaseDriver.countUsers();
    }
    
    // === Assertions fluidas ===
    
    /**
     * Inicia una cadena de assertions para un resultado de registro.
     */
    public UserAssertions assertThat(RegistrationResult result) {
        return new UserAssertions(result, this, emailDriver);
    }
}