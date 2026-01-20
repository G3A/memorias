package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.util.Map;
import java.util.Optional;

/**
 * Contexto que permite a las sincronizaciones consultar el estado
 * de los conceptos (cláusula WHERE)
 */
public class SyncContext {
    
    private final Map<String, Concept> concepts;
    
    public SyncContext(Map<String, Concept> concepts) {
        this.concepts = concepts;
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