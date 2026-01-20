package co.g3a.wysiwid.concepts.user;

import co.g3a.wysiwid.concepts.ActionResult;

import java.util.Map;
import java.util.UUID;

/**
 * FUNCIONES PURAS para el Concept User.
 * 
 * Cada acción:
 *   - Recibe estado actual + input
 *   - Retorna nuevo estado + output (o error)
 *   - SIN efectos secundarios
 *   - SIN I/O
 * 
 * Según el paper:
 *   actions
 *     register [user: U; name: string; email: string] => [user: U]
 *     register [user: U; name: string; email: string] => [error: string]
 */
public final class UserActions {
    
    private UserActions() {} // Solo métodos estáticos
    
    /**
     * register [user: U; name: string; email: string] => [user: U] | [error: string]
     */
    public static ActionResult<UserState> register(
            UserState state,
            UUID userId,
            String name,
            String email) {
        
        // Validaciones
        if (name == null || name.isBlank()) {
            return ActionResult.failure("Name is required");
        }
        
        if (email == null || !email.contains("@")) {
            return ActionResult.failure("Valid email is required");
        }
        
        if (name.length() < 3) {
            return ActionResult.failure("Name must be at least 3 characters");
        }
        
        // Unicidad
        if (state.hasUsername(name)) {
            return ActionResult.failure("Username already exists");
        }
        
        if (state.hasEmail(email)) {
            return ActionResult.failure("Email already exists");
        }
        
        // Nuevo estado
        UserState newState = state.withUser(userId, name, email);
        
        return ActionResult.success(
            newState,
            Map.of("user", userId)
        );
    }
    
    /**
     * delete [user: U] => [user: U, deleted: true] | [error: string]
     */
    public static ActionResult<UserState> delete(UserState state, UUID userId) {
        if (!state.hasUser(userId)) {
            return ActionResult.failure("User not found");
        }
        
        UserState newState = state.withoutUser(userId);
        
        return ActionResult.success(
            newState,
            Map.of("user", userId, "deleted", true)
        );
    }
    
    /**
     * findByEmail [email: string] => [user: U, name: string, email: string] | [error: string]
     */
    public static ActionResult<UserState> findByEmail(UserState state, String email) {
        return state.findByEmail(email)
            .map(userId -> ActionResult.success(
                state, // Estado no cambia (es query)
                Map.of(
                    "user", userId,
                    "name", state.getName(userId).orElse(""),
                    "email", email
                )
            ))
            .orElse(ActionResult.failure("User not found"));
    }
}