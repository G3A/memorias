package com.example.acceptance.dsl.users;

import com.example.acceptance.drivers.http.HttpResponse;

import java.util.Optional;
import java.util.UUID;

/**
 * Resultado de una operación de registro.
 * Encapsula la respuesta HTTP con métodos de dominio.
 */
public class RegistrationResult {
    
    private final HttpResponse response;
    private final UserBuilder userBuilder;
    
    public RegistrationResult(HttpResponse response, UserBuilder userBuilder) {
        this.response = response;
        this.userBuilder = userBuilder;
    }
    
    public boolean wasSuccessful() {
        return response.isSuccessful();
    }
    
    public boolean failed() {
        return !wasSuccessful();
    }
    
    public int statusCode() {
        return response.statusCode();
    }
    
    public Optional<UUID> getUserId() {
        return response.getBodyValue("id")
            .map(id -> UUID.fromString(id.toString()));
    }
    
    public Optional<String> getError() {
        return response.getError();
    }
    
    public String getEmail() {
        return userBuilder.getEmail();
    }
    
    public String getUsername() {
        return userBuilder.getUsername();
    }
    
    public HttpResponse rawResponse() {
        return response;
    }
}