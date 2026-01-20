package com.example.shared.domain;

import java.util.Map;
import java.util.Optional;

/**
 * Resultado de una acción de concepto.
 * Sealed interface para garantizar exhaustividad en pattern matching.
 */
public sealed interface ActionResult permits ActionResult.Success, ActionResult.Failure {
    
    record Success(Map<String, Object> output) implements ActionResult {
        public Success {
            output = Map.copyOf(output);
        }
        
        public Object get(String key) {
            return output.get(key);
        }
        
        @SuppressWarnings("unchecked")
        public <T> T getTyped(String key, Class<T> type) {
            Object value = output.get(key);
            if (type.isInstance(value)) {
                return (T) value;
            }
            return null;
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