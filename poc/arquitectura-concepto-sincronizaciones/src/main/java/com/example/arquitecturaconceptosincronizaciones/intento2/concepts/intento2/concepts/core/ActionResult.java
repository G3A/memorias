package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core;

import java.util.Map;
import java.util.Optional;

public sealed interface ActionResult permits ActionResult.Success, ActionResult.Failure {
    
    record Success(Map<String, Object> output) implements ActionResult {
        public Object get(String key) {
            return output.get(key);
        }
    }
    
    record Failure(String error) implements ActionResult {}
    
    default boolean isSuccess() {
        return this instanceof Success;
    }
    
    default Optional<Success> asSuccess() {
        return this instanceof Success s ? Optional.of(s) : Optional.empty();
    }
    
    default Optional<Failure> asFailure() {
        return this instanceof Failure f ? Optional.of(f) : Optional.empty();
    }
}