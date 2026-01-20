package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.user;



import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserConcept implements Concept {
    
    private final Set<UUID> users = ConcurrentHashMap.newKeySet();
    private final Map<UUID, String> names = new ConcurrentHashMap<>();
    private final Map<UUID, String> emails = new ConcurrentHashMap<>();
    private final Map<String, UUID> nameToUser = new ConcurrentHashMap<>();
    private final Map<String, UUID> emailToUser = new ConcurrentHashMap<>();
    
    @Override
    public String getName() {
        return "User";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "register" -> register(input);
            case "delete" -> delete(input);  // ← Nueva acción
            case "update" -> update(input);
            case "findByEmail" -> findByEmail(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult register(Map<String, Object> input) {
        UUID userId = (UUID) input.get("user");
        String name = (String) input.get("name");
        String email = (String) input.get("email");
        
        if (name == null || name.isBlank()) {
            return new ActionResult.Failure("Name is required");
        }
        if (email == null || !email.contains("@")) {
            return new ActionResult.Failure("Valid email is required");
        }
        if (nameToUser.containsKey(name)) {
            return new ActionResult.Failure("Username already exists");
        }
        if (emailToUser.containsKey(email)) {
            return new ActionResult.Failure("Email already exists");
        }
        
        users.add(userId);
        names.put(userId, name);
        emails.put(userId, email);
        nameToUser.put(name, userId);
        emailToUser.put(email, userId);
        
        return new ActionResult.Success(Map.of("user", userId));
    }
    
    /**
     * delete [ user: UUID ] => [ user: UUID ; deleted: true ]
     * delete [ user: UUID ] => [ error: String ]
     * 
     * Acción compensatoria: elimina un usuario previamente registrado
     */
    private ActionResult delete(Map<String, Object> input) {
        UUID userId = (UUID) input.get("user");
        
        if (!users.contains(userId)) {
            return new ActionResult.Failure("User not found");
        }
        
        // Eliminar de todos los índices
        String name = names.remove(userId);
        String email = emails.remove(userId);
        users.remove(userId);
        
        if (name != null) {
            nameToUser.remove(name);
        }
        if (email != null) {
            emailToUser.remove(email);
        }
        
        return new ActionResult.Success(Map.of(
            "user", userId,
            "deleted", true
        ));
    }
    
    private ActionResult update(Map<String, Object> input) {
        UUID userId = (UUID) input.get("user");
        
        if (!users.contains(userId)) {
            return new ActionResult.Failure("User not found");
        }
        
        if (input.containsKey("name")) {
            String newName = (String) input.get("name");
            if (nameToUser.containsKey(newName) && !nameToUser.get(newName).equals(userId)) {
                return new ActionResult.Failure("Username already taken");
            }
            String oldName = names.get(userId);
            nameToUser.remove(oldName);
            names.put(userId, newName);
            nameToUser.put(newName, userId);
        }
        
        return new ActionResult.Success(Map.of("user", userId));
    }
    
    private ActionResult findByEmail(Map<String, Object> input) {
        String email = (String) input.get("email");
        UUID userId = emailToUser.get(email);
        
        if (userId == null) {
            return new ActionResult.Failure("User not found");
        }
        
        return new ActionResult.Success(Map.of(
            "user", userId,
            "name", names.get(userId),
            "email", email
        ));
    }
    
    // Métodos de consulta
    public boolean exists(UUID userId) {
        return users.contains(userId);
    }
    
    public boolean existsByName(String name) {
        return nameToUser.containsKey(name);
    }
    
    public Optional<String> getName(UUID userId) {
        return Optional.ofNullable(names.get(userId));
    }
    
    public int getUserCount() {
        return users.size();
    }
}