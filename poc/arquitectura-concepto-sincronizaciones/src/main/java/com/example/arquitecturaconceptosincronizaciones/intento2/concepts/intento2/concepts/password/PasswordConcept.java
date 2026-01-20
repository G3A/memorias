package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.password;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Concept Password
 * Purpose: Almacenar y validar credenciales de usuario de forma segura
 * 
 * State:
 *   password: UUID -> String (hash)
 *   salt: UUID -> String
 */
public class PasswordConcept implements Concept {
    
    private static final int MIN_PASSWORD_LENGTH = 8;
    private final Map<UUID, String> passwords = new ConcurrentHashMap<>();
    private final Map<UUID, String> salts = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    
    @Override
    public String getName() {
        return "Password";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "set" -> set(input);
            case "check" -> check(input);
            case "validate" -> validate(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    /**
     * set [ user: UUID ; password: String ] => [ user: UUID ]
     * set [ user: UUID ; password: String ] => [ error: String ]
     */
    private ActionResult set(Map<String, Object> input) {
        UUID userId = (UUID) input.get("user");
        String password = (String) input.get("password");
        
        // Validar contraseña
        ActionResult validation = validate(Map.of("password", password));
        if (!validation.isSuccess()) {
            return validation;
        }
        
        // Generar salt y hash
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        
        passwords.put(userId, hash);
        salts.put(userId, salt);
        
        return new ActionResult.Success(Map.of("user", userId));
    }
    
    /**
     * check [ user: UUID ; password: String ] => [ valid: Boolean ]
     * check [ user: UUID ; password: String ] => [ error: String ]
     */
    private ActionResult check(Map<String, Object> input) {
        UUID userId = (UUID) input.get("user");
        String password = (String) input.get("password");
        
        if (!passwords.containsKey(userId)) {
            return new ActionResult.Failure("User has no password set");
        }
        
        String salt = salts.get(userId);
        String storedHash = passwords.get(userId);
        String computedHash = hashPassword(password, salt);
        
        boolean valid = storedHash.equals(computedHash);
        return new ActionResult.Success(Map.of("valid", valid));
    }
    
    /**
     * validate [ password: String ] => [ valid: Boolean ]
     */
    private ActionResult validate(Map<String, Object> input) {
        String password = (String) input.get("password");
        
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return new ActionResult.Failure(
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters"
            );
        }
        
        // Verificar que contenga al menos un número y una letra
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        
        if (!hasLetter || !hasDigit) {
            return new ActionResult.Failure(
                "Password must contain at least one letter and one digit"
            );
        }
        
        return new ActionResult.Success(Map.of("valid", true));
    }
    
    private String generateSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String toHash = password + salt;
            byte[] hash = md.digest(toHash.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }
}