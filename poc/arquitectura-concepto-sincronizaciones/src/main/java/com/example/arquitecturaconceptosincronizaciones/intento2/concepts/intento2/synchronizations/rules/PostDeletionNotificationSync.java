package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules;



import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncContext;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.Synchronization;

import java.util.*;

/**
 * sync PostDeleted
 * when {
 *     Post/delete: [] => [ post: ?post ]
 * }
 * where {
 *     Post: { ?post author: ?author }
 * }
 * then {
 *     Notification/send: [ recipient: ?author ; message: "Your post was deleted" ]
 * }
 */
public class PostDeletionNotificationSync implements Synchronization {
    
    @Override
    public String getName() {
        return "PostDeletionNotification";
    }
    
    @Override
    public boolean matches(List<ActionCompletion> completions, SyncContext context) {
        boolean hasPostDelete = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Post") && 
                c.actionName().equals("delete") &&
                c.isSuccess()
            );
        
        boolean hasNotification = completions.stream()
            .anyMatch(c -> 
                c.conceptName().equals("Notification") && 
                c.actionName().equals("send")
            );
        
        return hasPostDelete && !hasNotification;
    }
    
    @Override
    public Optional<Map<String, Object>> extractBindings(
            List<ActionCompletion> completions, 
            SyncContext context) {
        
        Optional<ActionCompletion> postDelete = completions.stream()
            .filter(c -> 
                c.conceptName().equals("Post") && 
                c.actionName().equals("delete") &&
                c.isSuccess()
            )
            .findFirst();
        
        if (postDelete.isEmpty()) {
            return Optional.empty();
        }
        
        // El autor está en el input de la acción delete
        UUID requestedBy = (UUID) postDelete.get().action().input().get("requestedBy");
        
        Map<String, Object> bindings = new HashMap<>();
        bindings.put("author", requestedBy);
        bindings.put("post", postDelete.get().result().asSuccess().get().get("post"));
        
        return Optional.of(bindings);
    }
    
    @Override
    public List<Action> generateActions(Map<String, Object> bindings, UUID flowId) {
        return List.of(
            Action.create("Notification", "send", Map.of(
                "recipient", bindings.get("author"),
                "message", "Your post has been deleted"
            ), flowId)
        );
    }
}