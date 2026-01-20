package com.example.acceptance.dsl.users;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Builder para crear datos de usuario en tests.
 * 
 * Uso:
 *   aUser().withEmail("john@example.com").withPassword("SecurePass123")
 */
public class UserBuilder {
    
    private UUID id = UUID.randomUUID();
    private String username = "testuser_" + System.currentTimeMillis();
    private String email = "test_" + System.currentTimeMillis() + "@example.com";
    private String password = "SecurePass123";
    
    public static UserBuilder aUser() {
        return new UserBuilder();
    }
    
    public static UserBuilder aUserWithWeakPassword() {
        return new UserBuilder().withPassword("weak");
    }
    
    public UserBuilder withId(UUID id) {
        this.id = id;
        return this;
    }
    
    public UserBuilder withUsername(String username) {
        this.username = username;
        return this;
    }
    
    public UserBuilder withEmail(String email) {
        this.email = email;
        return this;
    }
    
    public UserBuilder withPassword(String password) {
        this.password = password;
        return this;
    }
    
    public UUID getId() {
        return id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public Map<String, Object> toRequestBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("email", email);
        body.put("password", password);
        return body;
    }
}