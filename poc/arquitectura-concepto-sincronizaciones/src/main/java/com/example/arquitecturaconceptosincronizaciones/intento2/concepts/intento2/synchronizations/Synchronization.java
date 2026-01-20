package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Una sincronización define:
 * - WHEN: qué acciones completadas disparan la regla
 * - WHERE: condiciones sobre el estado de los conceptos
 * - THEN: qué acciones deben ejecutarse
 */
public interface Synchronization {
    
    String getName();
    
    /**
     * Determina si esta sincronización debe dispararse dados
     * los completions en el flujo actual
     */
    boolean matches(List<ActionCompletion> completions, SyncContext context);
    
    /**
     * Extrae los bindings de variables del pattern matching
     */
    Optional<Map<String, Object>> extractBindings(
        List<ActionCompletion> completions, 
        SyncContext context
    );
    
    /**
     * Genera las acciones a ejecutar dado los bindings
     */
    List<Action> generateActions(Map<String, Object> bindings, UUID flowId);
}