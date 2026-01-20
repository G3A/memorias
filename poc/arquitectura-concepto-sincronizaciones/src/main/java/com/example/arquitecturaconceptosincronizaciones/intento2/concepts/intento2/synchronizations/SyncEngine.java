package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Action;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Motor de sincronización que:
 * 1. Mantiene el registro de acciones completadas
 * 2. Evalúa sincronizaciones cuando hay nuevos completions
 * 3. Ejecuta las acciones resultantes
 * 4. Mantiene la proveniencia (qué sync causó qué acción)
 */
public class SyncEngine {
    
    private final Map<String, Concept> concepts;
    private final List<Synchronization> synchronizations;
    private final Map<UUID, List<ActionCompletion>> flowCompletions;
    private final Map<UUID, String> actionProvenance; // action -> sync name
    private final SyncContext context;
    
    public SyncEngine(Map<String, Concept> concepts) {
        this.concepts = concepts;
        this.synchronizations = new CopyOnWriteArrayList<>();
        this.flowCompletions = new ConcurrentHashMap<>();
        this.actionProvenance = new ConcurrentHashMap<>();
        this.context = new SyncContext(concepts);
    }
    
    public void registerSynchronization(Synchronization sync) {
        synchronizations.add(sync);
    }
    
    /**
     * Punto de entrada: ejecuta una acción inicial y procesa
     * todas las sincronizaciones resultantes
     */
    public FlowResult executeFlow(String conceptName, String actionName, Map<String, Object> input) {
        UUID flowId = UUID.randomUUID();
        flowCompletions.put(flowId, new CopyOnWriteArrayList<>());
        
        Action initialAction = Action.create(conceptName, actionName, input, flowId);
        executeAction(initialAction);
        
        return new FlowResult(
            flowId,
            List.copyOf(flowCompletions.get(flowId)),
            Map.copyOf(actionProvenance)
        );
    }
    
    private void executeAction(Action action) {
        Concept concept = concepts.get(action.conceptName());
        if (concept == null) {
            recordCompletion(action, new ActionResult.Failure("Concept not found: " + action.conceptName()));
            return;
        }
        
        ActionResult result = concept.execute(action.actionName(), action.input());
        recordCompletion(action, result);
    }
    
    private void recordCompletion(Action action, ActionResult result) {
        ActionCompletion completion = new ActionCompletion(action, result, Instant.now());
        
        List<ActionCompletion> completions = flowCompletions.get(action.flowId());
        completions.add(completion);
        
        // Evaluar sincronizaciones
        processSynchronizations(action.flowId(), completions);
    }
    
    private void processSynchronizations(UUID flowId, List<ActionCompletion> completions) {
        for (Synchronization sync : synchronizations) {
            if (shouldFire(sync, completions, flowId)) {
                sync.extractBindings(completions, context).ifPresent(bindings -> {
                    List<Action> actions = sync.generateActions(bindings, flowId);
                    for (Action action : actions) {
                        // Registrar proveniencia
                        actionProvenance.put(action.id(), sync.getName());
                        executeAction(action);
                    }
                });
            }
        }
    }
    
    private boolean shouldFire(Synchronization sync, List<ActionCompletion> completions, UUID flowId) {
        // Verificar que no se haya disparado ya para este conjunto de completions
        Set<String> firedSyncs = completions.stream()
            .map(c -> c.action().id())
            .map(actionProvenance::get)
            .filter(Objects::nonNull)
            .collect(java.util.stream.Collectors.toSet());
        
        if (firedSyncs.contains(sync.getName())) {
            // Verificar si hay nuevos completions desde la última vez
            // (simplificación: solo verificar si hay match)
        }
        
        return sync.matches(completions, context);
    }
    
    public record FlowResult(
        UUID flowId,
        List<ActionCompletion> completions,
        Map<UUID, String> provenance
    ) {
        public Optional<ActionCompletion> findCompletion(String concept, String action) {
            return completions.stream()
                .filter(c -> c.conceptName().equals(concept) && c.actionName().equals(action))
                .findFirst();
        }
        
        public List<ActionCompletion> getSuccessful() {
            return completions.stream()
                .filter(ActionCompletion::isSuccess)
                .toList();
        }
        
        public List<ActionCompletion> getFailures() {
            return completions.stream()
                .filter(c -> !c.isSuccess())
                .toList();
        }
    }
}