package co.g3a.wysiwid.infrastructure;


import co.g3a.wysiwid.concepts.ActionResult;
import co.g3a.wysiwid.concepts.password.PasswordActions;
import co.g3a.wysiwid.concepts.password.PasswordState;
import co.g3a.wysiwid.concepts.user.UserActions;
import co.g3a.wysiwid.concepts.user.UserState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.*;

/**
 * Motor de sincronización: orquesta concepts y aplica compensaciones.
 */
public class SyncEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(SyncEngine.class);
    
    private final ConceptStore store;
    private final SecureRandom random = new SecureRandom();
    
    public SyncEngine(ConceptStore store) {
        this.store = store;
    }
    
    /**
     * Ejecuta el flujo completo de registro.
     */
    public Result registerUser(String username, String email, String password) {
        UUID userId = UUID.randomUUID();
        
        logger.info("Starting registration flow for: {}", username);
        
        // 1. Registrar usuario
        UserState userState = store.getUserState();
        ActionResult<UserState> userResult = UserActions.register(
            userState, userId, username, email
        );
        
        if (!userResult.isSuccess()) {
            logger.warn("User registration failed: {}", userResult.getError().orElse(""));
            return Result.failure(userResult.getError().orElse("Registration failed"));
        }
        
        // Persistir estado de usuario
        store.setUserState(userResult.getNewState().orElseThrow());
        
        // 2. Establecer password (con salt generado aquí, en el shell)
        String salt = generateSalt();
        PasswordState passwordState = store.getPasswordState();
        ActionResult<PasswordState> passwordResult = PasswordActions.set(
            passwordState, userId, password, salt
        );
        
        if (!passwordResult.isSuccess()) {
            logger.warn("Password set failed, compensating: {}", passwordResult.getError().orElse(""));
            
            // COMPENSACIÓN: eliminar usuario
            ActionResult<UserState> deleteResult = UserActions.delete(
                store.getUserState(), userId
            );
            if (deleteResult.isSuccess()) {
                store.setUserState(deleteResult.getNewState().orElseThrow());
            }
            
            return Result.failure(passwordResult.getError().orElse("Password setup failed"));
        }
        
        // Persistir estado de password
        store.setPasswordState(passwordResult.getNewState().orElseThrow());
        
        logger.info("Registration successful: {} ({})", username, userId);
        
        return Result.success(userId);
    }
    
    private String generateSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    public record Result(boolean success, UUID userId, String error) {
        public static Result success(UUID userId) {
            return new Result(true, userId, null);
        }
        
        public static Result failure(String error) {
            return new Result(false, null, error);
        }
    }
}