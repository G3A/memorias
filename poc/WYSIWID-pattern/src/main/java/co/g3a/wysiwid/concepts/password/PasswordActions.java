package co.g3a.wysiwid.concepts.password;


import co.g3a.wysiwid.concepts.ActionResult;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * FUNCIONES PURAS para el Concept Password.
 * 
 * Nota: El hashing es determinístico (puro) dado el mismo salt.
 * En producción, el salt se genera externamente y se pasa como input.
 */
public final class PasswordActions {
    
    private static final int MIN_LENGTH = 8;
    
    private PasswordActions() {}
    
    /**
     * validate [password: string] => [valid: true] | [error: string]
     */
    public static ActionResult<PasswordState> validate(PasswordState state, String password) {
        List<String> errors = new ArrayList<>();
        
        if (password == null || password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters");
        } else {
            if (!password.chars().anyMatch(Character::isUpperCase)) {
                errors.add("Password must contain uppercase letter");
            }
            if (!password.chars().anyMatch(Character::isLowerCase)) {
                errors.add("Password must contain lowercase letter");
            }
            if (!password.chars().anyMatch(Character::isDigit)) {
                errors.add("Password must contain digit");
            }
        }
        
        if (!errors.isEmpty()) {
            return ActionResult.failure(String.join("; ", errors));
        }
        
        return ActionResult.success(state, Map.of("valid", true));
    }
    
    /**
     * set [user: U; password: string; salt: string] => [user: U] | [error: string]
     * 
     * El salt se genera externamente (en el shell) para mantener esta función pura.
     */
    public static ActionResult<PasswordState> set(
            PasswordState state,
            UUID userId,
            String password,
            String salt) {
        
        // Validar primero
        var validation = validate(state, password);
        if (!validation.isSuccess()) {
            return ActionResult.failure(validation.getError().orElse("Invalid password"));
        }
        
        // Hashear (operación pura dado el mismo input)
        String hash = hash(password, salt);
        
        // Nuevo estado
        PasswordState newState = state.withPassword(userId, hash, salt);
        
        return ActionResult.success(newState, Map.of("user", userId));
    }
    
    /**
     * check [user: U; password: string] => [valid: boolean] | [error: string]
     */
    public static ActionResult<PasswordState> check(
            PasswordState state,
            UUID userId,
            String password) {
        
        if (!state.hasPassword(userId)) {
            return ActionResult.failure("User has no password");
        }
        
        String storedHash = state.getHash(userId).orElseThrow();
        String salt = state.getSalt(userId).orElseThrow();
        String computedHash = hash(password, salt);
        
        boolean valid = storedHash.equals(computedHash);
        
        return ActionResult.success(state, Map.of("valid", valid));
    }
    
    // Función pura de hashing
    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((password + salt).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}