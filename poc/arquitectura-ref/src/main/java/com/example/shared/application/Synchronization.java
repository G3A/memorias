package com.example.shared.application;

import com.example.shared.domain.Action;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Define una regla de sincronización entre conceptos.
 * 
 * Estructura:
 * - WHEN: Acciones completadas que disparan la regla
 * - WHERE: Condiciones sobre el estado (opcional)
 * - THEN: Acciones a ejecutar
 * 
 * Las sincronizaciones son la capa de APLICACIÓN en DDD,
 * orquestando la interacción entre conceptos del DOMINIO.
 */
public interface Synchronization {
    
    /**
     * @return Nombre único de la sincronización (para auditoría)
     */
    String getName();
    
    /**
     * Evalúa si esta sincronización debe dispararse.
     * Implementa la cláusula WHEN.
     */
    boolean matches(List<ActionCompletion> completions, SyncContext context);
    
    /**
     * Extrae bindings de variables del contexto.
     * Implementa la cláusula WHERE.
     */
    Optional<Map<String, Object>> extractBindings(
        List<ActionCompletion> completions, 
        SyncContext context
    );
    
    /**
     * Genera las acciones a ejecutar.
     * Implementa la cláusula THEN.
     */
    List<Action> generateActions(Map<String, Object> bindings, UUID flowId);
}