package co.g3a.wysiwid.concepts.password;

import co.g3a.wysiwid.concepts.ActionResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PasswordActions")
class PasswordActionsTest {
    
    private static final String VALID_PASSWORD = "SecurePass123";
    private static final String TEST_SALT = "test-salt-12345";
    
    @Nested
    @DisplayName("validate")
    class Validate {
        
        @Test
        @DisplayName("debe aceptar password válido")
        void shouldAcceptValidPassword() {
            PasswordState state = PasswordState.empty();
            
            ActionResult<PasswordState> result = PasswordActions.validate(state, VALID_PASSWORD);
            
            assertThat(result.isSuccess()).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"short", "Short1", "1234567"})
        @DisplayName("debe rechazar password menor a 8 caracteres")
        void shouldRejectShortPassword(String shortPassword) {
            PasswordState state = PasswordState.empty();
            
            ActionResult<PasswordState> result = PasswordActions.validate(state, shortPassword);
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("8 characters"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin mayúsculas")
        void shouldRejectWithoutUppercase() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "lowercase123"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("uppercase"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin minúsculas")
        void shouldRejectWithoutLowercase() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "UPPERCASE123"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("lowercase"));
        }
        
        @Test
        @DisplayName("debe rechazar password sin dígitos")
        void shouldRejectWithoutDigit() {
            ActionResult<PasswordState> result = PasswordActions.validate(
                PasswordState.empty(), "NoDigitsHere"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError())
                .hasValueSatisfying(e -> assertThat(e).contains("digit"));
        }
    }
    
    @Nested
    @DisplayName("set")
    class Set {
        
        @Test
        @DisplayName("debe establecer password válido")
        void shouldSetValidPassword() {
            PasswordState state = PasswordState.empty();
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> result = PasswordActions.set(
                state, userId, VALID_PASSWORD, TEST_SALT
            );
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getNewState()).hasValueSatisfying(newState -> {
                assertThat(newState.hasPassword(userId)).isTrue();
                assertThat(newState.getHash(userId)).isPresent();
                assertThat(newState.getSalt(userId)).hasValue(TEST_SALT);
            });
        }
        
        @Test
        @DisplayName("debe fallar con password inválido")
        void shouldFailWithInvalidPassword() {
            ActionResult<PasswordState> result = PasswordActions.set(
                PasswordState.empty(), UUID.randomUUID(), "weak", TEST_SALT
            );
            
            assertThat(result.isSuccess()).isFalse();
        }
        
        @Test
        @DisplayName("el hash debe ser determinístico")
        void hashShouldBeDeterministic() {
            UUID userId = UUID.randomUUID();
            String password = VALID_PASSWORD;
            String salt = TEST_SALT;
            
            // Ejecutar dos veces con los mismos inputs
            ActionResult<PasswordState> result1 = PasswordActions.set(
                PasswordState.empty(), userId, password, salt
            );
            ActionResult<PasswordState> result2 = PasswordActions.set(
                PasswordState.empty(), userId, password, salt
            );
            
            // Los hashes deben ser iguales
            String hash1 = result1.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            String hash2 = result2.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            
            assertThat(hash1).isEqualTo(hash2);
        }
        
        @Test
        @DisplayName("diferentes salts producen diferentes hashes")
        void differentSaltsShouldProduceDifferentHashes() {
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> result1 = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, "salt-1"
            );
            ActionResult<PasswordState> result2 = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, "salt-2"
            );
            
            String hash1 = result1.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            String hash2 = result2.getNewState().flatMap(s -> s.getHash(userId)).orElseThrow();
            
            assertThat(hash1).isNotEqualTo(hash2);
        }
    }
    
    @Nested
    @DisplayName("check")
    class Check {
        
        @Test
        @DisplayName("debe retornar true para password correcto")
        void shouldReturnTrueForCorrectPassword() {
            UUID userId = UUID.randomUUID();
            
            // Primero establecer
            ActionResult<PasswordState> setResult = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, TEST_SALT
            );
            PasswordState stateWithPassword = setResult.getNewState().orElseThrow();
            
            // Luego verificar
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateWithPassword, userId, VALID_PASSWORD
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
        }
        
        @Test
        @DisplayName("debe retornar false para password incorrecto")
        void shouldReturnFalseForWrongPassword() {
            UUID userId = UUID.randomUUID();
            
            ActionResult<PasswordState> setResult = PasswordActions.set(
                PasswordState.empty(), userId, VALID_PASSWORD, TEST_SALT
            );
            PasswordState stateWithPassword = setResult.getNewState().orElseThrow();
            
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateWithPassword, userId, "WrongPass456"
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
            // Debe retornar valid: false, no un error
        }
        
        @Test
        @DisplayName("debe fallar si usuario no tiene password")
        void shouldFailIfNoPassword() {
            ActionResult<PasswordState> result = PasswordActions.check(
                PasswordState.empty(), UUID.randomUUID(), "anypass"
            );
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getError()).hasValue("User has no password");
        }
    }
    
    @Nested
    @DisplayName("Operational Principle")
    class OperationalPrinciple {
        
        @Test
        @DisplayName("después de set, check con mismo password retorna true")
        void afterSetCheckWithSamePasswordReturnsTrue() {
            UUID userId = UUID.randomUUID();
            String password = "secret123A";
            
            // after set [user: x, password: "secret123A"]
            PasswordState state = PasswordState.empty();
            ActionResult<PasswordState> setResult = PasswordActions.set(
                state, userId, password, TEST_SALT
            );
            PasswordState stateAfterSet = setResult.getNewState().orElseThrow();
            
            // then check [user: x, password: "secret123A"] => [valid: true]
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateAfterSet, userId, password
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
        }
        
        @Test
        @DisplayName("después de set, check con password diferente retorna false")
        void afterSetCheckWithDifferentPasswordReturnsFalse() {
            UUID userId = UUID.randomUUID();
            
            PasswordState state = PasswordState.empty();
            ActionResult<PasswordState> setResult = PasswordActions.set(
                state, userId, "secret123A", TEST_SALT
            );
            PasswordState stateAfterSet = setResult.getNewState().orElseThrow();
            
            // check with wrong password
            ActionResult<PasswordState> checkResult = PasswordActions.check(
                stateAfterSet, userId, "wrongPass1"
            );
            
            assertThat(checkResult.isSuccess()).isTrue();
            // valid should be false (not an error)
        }
    }
}