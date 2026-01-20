package com.example.shared.application;

import com.example.shared.domain.Concept;

import java.util.Map;
import java.util.Optional;

/**
 * Contexto para que las sincronizaciones consulten el estado de conceptos.
 * Implementa el patrón WHERE del lenguaje de sincronizaciones.
 */
public class SyncContext {
    
    private final Map<String, Concept> concepts;
    
    public SyncContext(Map<String, Concept> concepts) {
        this.concepts = Map.copyOf(concepts);
    }
    
    @SuppressWarnings("unchecked")
    public <T extends Concept> Optional<T> getConcept(String name, Class<T> type) {
        Concept concept = concepts.get(name);
        if (concept != null && type.isInstance(concept)) {
            return Optional.of((T) concept);
        }
        return Optional.empty();
    }
    
    public Optional<Concept> getConcept(String name) {
        return Optional.ofNullable(concepts.get(name));
    }
}