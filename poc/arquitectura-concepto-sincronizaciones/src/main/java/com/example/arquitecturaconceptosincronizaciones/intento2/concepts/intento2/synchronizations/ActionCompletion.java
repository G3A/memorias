package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations;



import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;

import java.time.Instant;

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