package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncContext;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.Synchronization;

import java.util.*;

public class RegistrationPasswordSync implements Synchronization {
    
    @Override
    public String getName() {
        return "RegistrationPassword";
    }
    
    @Override
    public boolean matches(List<ActionCompletion> completions, SyncContext context) {
        boolean hasUserRegister = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            );
        
        boolean hasPasswordSet = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Password") && 
                c.actionName().equals("set")
            );
        
        // Solo disparar si hay password en el input original
        boolean hasPasswordInInput = completions.stream()
            .filter(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            )
            .anyMatch(c -> {
                Object password = c.action().input().get("password");
                return password != null && !password.toString().isEmpty();
            });
        
        return hasUserRegister && !hasPasswordSet && hasPasswordInInput;
    }
    
    @Override
    public Optional<Map<String, Object>> extractBindings(
            List<ActionCompletion> completions, 
            SyncContext context) {
        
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
        Object password = completion.action().input().get("password");
        
        // Si no hay password, no generar bindings
        if (password == null) {
            return Optional.empty();
        }
        
        Map<String, Object> bindings = new HashMap<>();
        
        completion.result().asSuccess().ifPresent(success -> 
            bindings.put("user", success.get("user"))
        );
        
        bindings.put("password", password);
        
        return Optional.of(bindings);
    }
    
    @Override
    public List<Action> generateActions(Map<String, Object> bindings, UUID flowId) {
        List<Action> actions = new ArrayList<>();
        
        Object user = bindings.get("user");
        Object password = bindings.get("password");
        
        // Validación defensiva
        if (user == null || password == null) {
            return actions; // Lista vacía, no generar acciones
        }
        
        Map<String, Object> input = new HashMap<>();
        input.put("user", user);
        input.put("password", password);
        
        actions.add(Action.create("Password", "set", input, flowId));
        
        return actions;
    }
}