package co.g3a.wysiwid.concepts;

import java.util.Map;
import java.util.Optional;

/**
 * Resultado de una acción: nuevo estado + output o error.
 */
public sealed interface ActionResult<S> permits ActionResult.Success, ActionResult.Failure {
    
    record Success<S>(S newState, Map<String, Object> output) implements ActionResult<S> {
        public Success(S newState) {
            this(newState, Map.of());
        }
    }
    
    record Failure<S>(String error) implements ActionResult<S> {}
    
    default boolean isSuccess() {
        return this instanceof Success;
    }
    
    default Optional<S> getNewState() {
        return this instanceof Success<S> s ? Optional.of(s.newState()) : Optional.empty();
    }
    
    default Optional<String> getError() {
        return this instanceof Failure<S> f ? Optional.of(f.error()) : Optional.empty();
    }
    
    static <S> ActionResult<S> success(S newState, Map<String, Object> output) {
        return new Success<>(newState, output);
    }
    
    static <S> ActionResult<S> success(S newState) {
        return new Success<>(newState);
    }
    
    static <S> ActionResult<S> failure(String error) {
        return new Failure<>(error);
    }
}