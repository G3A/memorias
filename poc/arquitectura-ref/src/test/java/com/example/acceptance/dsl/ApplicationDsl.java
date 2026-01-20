package com.example.acceptance.dsl;

import com.example.acceptance.drivers.database.DatabaseDriver;
import com.example.acceptance.drivers.email.EmailDriver;
import com.example.acceptance.drivers.http.RestApiDriver;
import com.example.acceptance.dsl.users.UserDsl;

/**
 * Entry point del DSL.
 * 
 * Proporciona acceso fluido a todas las operaciones del sistema
 * usando vocabulario del dominio de negocio.
 */
public class ApplicationDsl {
    
    private final RestApiDriver restApiDriver;
    private final DatabaseDriver databaseDriver;
    private final EmailDriver emailDriver;
    
    private final UserDsl userDsl;
    
    public ApplicationDsl(
            RestApiDriver restApiDriver, 
            DatabaseDriver databaseDriver,
            EmailDriver emailDriver) {
        this.restApiDriver = restApiDriver;
        this.databaseDriver = databaseDriver;
        this.emailDriver = emailDriver;
        
        this.userDsl = new UserDsl(restApiDriver, databaseDriver, emailDriver);
    }
    
    /**
     * DSL para operaciones de usuarios.
     */
    public UserDsl users() {
        return userDsl;
    }
    
    /**
     * Acceso directo a verificación de emails.
     */
    public EmailDriver emails() {
        return emailDriver;
    }
    
    /**
     * Acceso directo a la base de datos (para verificaciones).
     */
    public DatabaseDriver database() {
        return databaseDriver;
    }
}