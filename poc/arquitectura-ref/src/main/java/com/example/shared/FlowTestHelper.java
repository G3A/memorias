package com.example.shared;

import com.example.shared.application.ActionCompletion;
import com.example.shared.application.SyncEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Helper para analizar resultados de flujos en tests.
 */
public class FlowTestHelper {
    
    private static final Logger logger = LoggerFactory.getLogger(FlowTestHelper.class);
    
    private final SyncEngine.FlowResult result;
    
    private FlowTestHelper(SyncEngine.FlowResult result) {
        this.result = result;
    }
    
    public static FlowTestHelper of(SyncEngine.FlowResult result) {
        return new FlowTestHelper(result);
    }
    
    public FlowTestHelper logSummary(String description) {
        logger.info("=== {} ===", description);
        logger.info("Flow ID: {}", result.flowId());
        logger.info("Total: {}, Success: {}, Failed: {}", 
            getTotalCount(), getSuccessfulCount(), getFailedCount());
        return this;
    }
    
    public FlowTestHelper logDetails() {
        logger.debug("Actions:");
        for (int i = 0; i < result.completions().size(); i++) {
            ActionCompletion c = result.completions().get(i);
            String status = c.isSuccess() ? "✓" : "✗";
            String sync = result.provenance().get(c.action().id());
            String trigger = sync != null ? " (by " + sync + ")" : " (initial)";
            
            logger.debug("  {}. {}/{} [{}]{}", 
                i + 1, c.conceptName(), c.actionName(), status, trigger);
            
            if (!c.isSuccess()) {
                c.result().asFailure().ifPresent(f -> 
                    logger.debug("     Error: {}", f.error())
                );
            }
        }
        return this;
    }
    
    // Consultas
    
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