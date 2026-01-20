package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncContext;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.Synchronization;

import java.util.*;

/**
 * Esta sincronización valida la contraseña ANTES de crear el usuario,
 * evitando el bug mencionado en el paper donde un usuario se crea
 * con contraseña inválida.
 * 
 * sync ValidateRegistrationPassword
 * when {
 *     Web/request: [ method: "register" ; password: ?password ] => []
 * }
 * then {
 *     Password/validate: [ password: ?password ]
 * }
 */
public class ValidatePasswordBeforeRegistrationSync implements Synchronization {
    
    @Override
    public String getName() {
        return "ValidatePasswordBeforeRegistration";
    }
    
    @Override
    public boolean matches(List<ActionCompletion> completions, SyncContext context) {
        // Buscar request de registro
        boolean hasRegisterRequest = completions.stream()
            .anyMatch(c -> {
                if (!c.conceptName().equals("Web") || !c.actionName().equals("request")) {
                    return false;
                }
                Object method = c.action().input().get("method");
                return "register".equals(method) && c.isSuccess();
            });
        
        // Verificar que no se haya validado ya
        boolean hasValidation = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Password") && 
                c.actionName().equals("validate")
            );
        
        return hasRegisterRequest && !hasValidation;
    }
    
    @Override
    public Optional<Map<String, Object>> extractBindings(
            List<ActionCompletion> completions, 
            SyncContext context) {
        
        return completions.stream()
            .filter(c -> 
                c.conceptName().equals("Web") && 
                c.actionName().equals("request") &&
                "register".equals(c.action().input().get("method"))
            )
            .findFirst()
            .map(c -> Map.of("password", c.action().input().get("password")));
    }
    
    @Override
    public List<Action> generateActions(Map<String, Object> bindings, UUID flowId) {
        return List.of(
            Action.create("Password", "validate", Map.of(
                "password", bindings.get("password")
            ), flowId)
        );
    }
}