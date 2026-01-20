package com.example.shared.application;

import com.example.shared.domain.Action;
import com.example.shared.domain.ActionResult;

import java.time.Instant;

/**
 * Registro inmutable de una acción completada.
 * Forma parte del log de auditoría del flujo.
 */
public record ActionCompletion(
    Action action,
    ActionResult result,
    Instant completedAt
) {
    public boolean isSuccess() {
        return result.isSuccess();
    }
    
    public String conceptName() {
        return action.conceptName();
    }
    
    public String actionName() {
        return action.actionName();
    }
}