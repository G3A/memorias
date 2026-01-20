package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.test;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Helper para analizar y verificar resultados de flujos en tests.
 * Encapsula la lógica de logging y proporciona métodos de consulta.
 */
public class FlowResultAnalyzer {
    
    private static final Logger logger = LoggerFactory.getLogger(FlowResultAnalyzer.class);
    
    private final SyncEngine.FlowResult result;
    
    public FlowResultAnalyzer(SyncEngine.FlowResult result) {
        this.result = result;
    }
    
    public static FlowResultAnalyzer of(SyncEngine.FlowResult result) {
        return new FlowResultAnalyzer(result);
    }
    
    public FlowResultAnalyzer logSummary(String description) {
        logger.info("=== {} ===", description);
        logger.info("Flow ID: {}", result.flowId());
        logger.info("Total completions: {}", result.completions().size());
        logger.info("Successful: {}", getSuccessfulCount());
        logger.info("Failed: {}", getFailedCount());
        return this;
    }
    
    public FlowResultAnalyzer logDetails() {
        logger.debug("Action details:");
        for (int i = 0; i < result.completions().size(); i++) {
            ActionCompletion c = result.completions().get(i);
            String status = c.isSuccess() ? "SUCCESS" : "FAILURE";
            String syncName = result.provenance().get(c.action().id());
            String trigger = syncName != null ? "(by " + syncName + ")" : "(initial)";
            
            logger.debug("  {}. {}/{} -> {} {}", 
                i + 1, 
                c.conceptName(), 
                c.actionName(), 
                status,
                trigger
            );
            
            if (!c.isSuccess()) {
                c.result().asFailure().ifPresent(f -> 
                    logger.debug("     Error: {}", f.error())
                );
            }
        }
        return this;
    }
    
    public FlowResultAnalyzer logProvenance() {
        logger.debug("Provenance chain:");
        for (ActionCompletion completion : result.completions()) {
            String causedBy = result.provenance().get(completion.action().id());
            String cause = causedBy != null ? "caused by: " + causedBy : "initial action";
            String status = completion.isSuccess() ? "✓" : "✗";
            
            logger.debug("  {}/{} [{}] <- {}", 
                completion.conceptName(),
                completion.actionName(),
                status,
                cause
            );
        }
        return this;
    }
    
    // Métodos de consulta
    
    public UUID flowId() {
        return result.flowId();
    }
    
    public int getTotalCount() {
        return result.completions().size();
    }
    
    public int getSuccessfulCount() {
        return (int) result.completions().stream().filter(ActionCompletion::isSuccess).count();
    }
    
    public int getFailedCount() {
        return (int) result.completions().stream().filter(c -> !c.isSuccess()).count();
    }
    
    public boolean hasCompletion(String concept, String action) {
        return result.findCompletion(concept, action).isPresent();
    }
    
    public boolean hasSuccessfulCompletion(String concept, String action) {
        return result.findCompletion(concept, action)
            .map(ActionCompletion::isSuccess)
            .orElse(false);
    }
    
    public boolean hasFailedCompletion(String concept, String action) {
        return result.findCompletion(concept, action)
            .map(c -> !c.isSuccess())
            .orElse(false);
    }
    
    public Optional<String> getError(String concept, String action) {
        return result.findCompletion(concept, action)
            .filter(c -> !c.isSuccess())
            .flatMap(c -> c.result().asFailure())
            .map(f -> f.error());
    }
    
    public Optional<String> getProvenanceFor(String concept, String action) {
        return result.findCompletion(concept, action)
            .map(c -> result.provenance().get(c.action().id()));
    }
    
    public List<String> getActionSequence() {
        return result.completions().stream()
            .map(c -> c.conceptName() + "/" + c.actionName())
            .collect(Collectors.toList());
    }
    
    public boolean wasTriggeredBy(String concept, String action, String syncName) {
        return getProvenanceFor(concept, action)
            .map(p -> p.equals(syncName))
            .orElse(false);
    }
    
    public SyncEngine.FlowResult getResult() {
        return result;
    }
}