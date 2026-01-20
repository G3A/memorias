package com.example.features.registration.application.syncs;

import com.example.shared.application.ActionCompletion;
import com.example.shared.application.SyncContext;
import com.example.shared.application.Synchronization;
import com.example.shared.domain.Action;

import java.util.*;

/**
 * sync NewPassword
 * when {
 *     User/register: [] => [ user: ?user ]
 * }
 * then {
 *     Password/set: [ user: ?user ; password: ?password ]
 * }
 * 
 * Esta sincronización asegura que cuando un usuario se registra,
 * su contraseña se establece automáticamente.
 */
public class RegistrationPasswordSync implements Synchronization {
    
    @Override
    public String getName() {
        return "RegistrationPassword";
    }
    
    @Override
    public boolean matches(List<ActionCompletion> completions, SyncContext context) {
        // Buscar User/register exitoso
        boolean hasUserRegister = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            );
        
        // Verificar que no se haya establecido ya la contraseña en este flujo
        boolean hasPasswordSet = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Password") && 
                c.actionName().equals("set")
            );
        
        return hasUserRegister && !hasPasswordSet;
    }
    
    @Override
    public Optional<Map<String, Object>> extractBindings(
            List<ActionCompletion> completions, 
            SyncContext context) {
        
        // Encontrar el completion de registro de usuario
        Optional<ActionCompletion> userRegister = completions.stream()
            .filter(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            )
            .findFirst();
        
        if (userRegister.isEmpty()) {
            return Optional.empty();
        }
        
        ActionCompletion completion = userRegister.get();
        Map<String, Object> bindings = new HashMap<>();
        
        // Extraer user del output
        completion.result().asSuccess().ifPresent(success -> {
            bindings.put("user", success.get("user"));
        });
        
        // Extraer password del input original
        Object password = completion.action().input().get("password");
        if (password != null) {
            bindings.put("password", password);
        }
        
        return Optional.of(bindings);
    }
    
    @Override
    public List<Action> generateActions(Map<String, Object> bindings, UUID flowId) {
        return List.of(
            Action.create("Password", "set", Map.of(
                "user", bindings.get("user"),
                "password", bindings.get("password")
            ), flowId)
        );
    }
}