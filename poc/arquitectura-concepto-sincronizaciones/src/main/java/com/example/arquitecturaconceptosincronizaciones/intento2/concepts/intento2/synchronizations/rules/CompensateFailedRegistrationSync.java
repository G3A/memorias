package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncContext;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.Synchronization;

import java.util.*;

/**
 * SINCRONIZACIÓN COMPENSATORIA
 * 
 * Esta sincronización implementa el patrón del paper donde en lugar de
 * transacciones tradicionales, usamos acciones que "compensan" o deshacen
 * los efectos de acciones anteriores cuando algo falla.
 * 
 * sync CompensateFailedRegistration
 * when {
 *     User/register: [] => [ user: ?user ]      // Usuario fue creado exitosamente
 *     Password/set: [] => [ error: ?error ]     // PERO el password falló
 * }
 * then {
 *     User/delete: [ user: ?user ]              // Compensar: eliminar el usuario
 * }
 * 
 * Esto garantiza consistencia eventual: si el password no se puede establecer,
 * el usuario no debería existir.
 */
public class CompensateFailedRegistrationSync implements Synchronization {
    
    @Override
    public String getName() {
        return "CompensateFailedRegistration";
    }
    
    @Override
    public boolean matches(List<ActionCompletion> completions, SyncContext context) {
        // Condición 1: User/register tuvo éxito
        boolean userCreatedSuccessfully = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            );
        
        // Condición 2: Password/set falló
        boolean passwordSetFailed = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Password") && 
                c.actionName().equals("set") &&
                !c.isSuccess()  // ← El password FALLÓ
            );
        
        // Condición 3: No hemos compensado ya (evitar loop infinito)
        boolean alreadyCompensated = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("delete")
            );
        
        // Solo disparar si: usuario creado + password falló + no compensado aún
        return userCreatedSuccessfully && passwordSetFailed && !alreadyCompensated;
    }
    
    @Override
    public Optional<Map<String, Object>> extractBindings(
            List<ActionCompletion> completions, 
            SyncContext context) {
        
        // Buscar el completion exitoso de User/register para obtener el userId
        Optional<ActionCompletion> userRegisterCompletion = completions.stream()
            .filter(c -> 
                c.conceptName().equals("User") && 
                c.actionName().equals("register") &&
                c.isSuccess()
            )
            .findFirst();
        
        if (userRegisterCompletion.isEmpty()) {
            return Optional.empty();
        }
        
        // Extraer el userId del resultado exitoso
        return userRegisterCompletion.get()
            .result()
            .asSuccess()
            .map(success -> {
                Map<String, Object> bindings = new HashMap<>();
                bindings.put("user", success.get("user"));
                
                // También extraer el error para logging/auditoría
                completions.stream()
                    .filter(c -> 
                        c.conceptName().equals("Password") && 
                        c.actionName().equals("set") &&
                        !c.isSuccess()
                    )
                    .findFirst()
                    .flatMap(c -> c.result().asFailure())
                    .ifPresent(failure -> bindings.put("reason", failure.error()));
                
                return bindings;
            });
    }
    
    @Override
    public List<Action> generateActions(Map<String, Object> bindings, UUID flowId) {
        List<Action> actions = new ArrayList<>();
        
        Map<String, Object> input = new HashMap<>();
        input.put("user", bindings.get("user"));
        
        // Generar la acción compensatoria: eliminar el usuario
        actions.add(Action.create("User", "delete", input, flowId));
        
        return actions;
    }
}