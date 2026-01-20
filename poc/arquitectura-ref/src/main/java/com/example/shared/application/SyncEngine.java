package com.example.shared.application;

import com.example.shared.domain.Action;
import com.example.shared.domain.ActionResult;
import com.example.shared.domain.Concept;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Motor de sincronización que orquesta la ejecución de conceptos.
 * 
 * Responsabilidades:
 * - Ejecutar acciones de conceptos
 * - Evaluar sincronizaciones reactivamente
 * - Mantener registro de proveniencia (auditoría)
 * - Gestionar flujos de acciones
 */
public class SyncEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(SyncEngine.class);
    
    private final Map<String, Concept> concepts;
    private final List<Synchronization> synchronizations;
    private final Map<UUID, List<ActionCompletion>> flowCompletions;
    private final Map<UUID, String> actionProvenance;
    private final SyncContext context;
    
    public SyncEngine(Map<String, Concept> concepts) {
        this.concepts = new ConcurrentHashMap<>(concepts);
        this.synchronizations = new CopyOnWriteArrayList<>();
        this.flowCompletions = new ConcurrentHashMap<>();
        this.actionProvenance = new ConcurrentHashMap<>();
        this.context = new SyncContext(concepts);
    }
    
    public void registerSynchronization(Synchronization sync) {
        synchronizations.add(sync);
        logger.debug("Registered synchronization: {}", sync.getName());
    }
    
    public void registerConcept(Concept concept) {
        concepts.put(concept.getName(), concept);
        logger.debug("Registered concept: {}", concept.getName());
    }
    
    /**
     * Ejecuta un flujo completo iniciando con la acción especificada.
     */
    public FlowResult executeFlow(String conceptName, String actionName, Map<String, Object> input) {
        UUID flowId = UUID.randomUUID();
        flowCompletions.put(flowId, new CopyOnWriteArrayList<>());
        
        logger.info("Starting flow {} with {}/{}", flowId, conceptName, actionName);
        
        Action initialAction = Action.create(conceptName, actionName, input, flowId);
        executeAction(initialAction);
        
        FlowResult result = new FlowResult(
            flowId,
            List.copyOf(flowCompletions.get(flowId)),
            Map.copyOf(filterProvenanceByFlow(flowId))
        );
        
        logger.info("Flow {} completed with {} actions", flowId, result.completions().size());
        
        return result;
    }
    
    private Map<UUID, String> filterProvenanceByFlow(UUID flowId) {
        Map<UUID, String> filtered = new HashMap<>();
        for (ActionCompletion completion : flowCompletions.get(flowId)) {
            UUID actionId = completion.action().id();
            if (actionProvenance.containsKey(actionId)) {
                filtered.put(actionId, actionProvenance.get(actionId));
            }
        }
        return filtered;
    }
    
    private void executeAction(Action action) {
        logger.debug("Executing action: {}/{}", action.conceptName(), action.actionName());
        
        Concept concept = concepts.get(action.conceptName());
        if (concept == null) {
            logger.error("Concept not found: {}", action.conceptName());
            recordCompletion(action, new ActionResult.Failure("Concept not found: " + action.conceptName()));
            return;
        }
        
        ActionResult result = concept.execute(action.actionName(), action.input());
        
        if (result.isSuccess()) {
            logger.debug("Action succeeded: {}/{}", action.conceptName(), action.actionName());
        } else {
            result.asFailure().ifPresent(f -> 
                logger.debug("Action failed: {}/{} - {}", action.conceptName(), action.actionName(), f.error())
            );
        }
        
        recordCompletion(action, result);
    }
    
    private void recordCompletion(Action action, ActionResult result) {
        ActionCompletion completion = new ActionCompletion(action, result, Instant.now());
        
        List<ActionCompletion> completions = flowCompletions.get(action.flowId());
        completions.add(completion);
        
        processSynchronizations(action.flowId(), completions);
    }
    
    private void processSynchronizations(UUID flowId, List<ActionCompletion> completions) {
        for (Synchronization sync : synchronizations) {
            if (shouldFire(sync, completions)) {
                logger.debug("Synchronization matched: {}", sync.getName());
                
                sync.extractBindings(completions, context).ifPresent(bindings -> {
                    List<Action> actions = sync.generateActions(bindings, flowId);
                    
                    for (Action action : actions) {
                        actionProvenance.put(action.id(), sync.getName());
                        logger.debug("Action {} triggered by {}", 
                            action.conceptName() + "/" + action.actionName(), 
                            sync.getName()
                        );
                        executeAction(action);
                    }
                });
            }
        }
    }
    
    private boolean shouldFire(Synchronization sync, List<ActionCompletion> completions) {
        Set<String> alreadyFiredSyncs = new HashSet<>();
        
        for (ActionCompletion c : completions) {
            String syncName = actionProvenance.get(c.action().id());
            if (syncName != null) {
                alreadyFiredSyncs.add(syncName);
            }
        }
        
        if (alreadyFiredSyncs.contains(sync.getName())) {
            return false;
        }
        
        return sync.matches(completions, context);
    }
    
    /**
     * Resultado de un flujo de ejecución.
     */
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
        
        public List<String> getActionSequence() {
            return completions.stream()
                .map(c -> c.conceptName() + "/" + c.actionName())
                .toList();
        }
    }
}