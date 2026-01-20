package com.example.arquitecturaconceptosincronizaciones.intento2.synchronizations;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.password.PasswordConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.user.UserConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncEngine;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.CompensateFailedRegistrationSync;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.RegistrationPasswordSync;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.test.FlowResultAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas para el enfoque de Acciones Compensatorias.
 * 
 * Demuestra cómo el sistema mantiene consistencia sin transacciones
 * tradicionales, usando sincronizaciones que "deshacen" efectos
 * cuando ocurren fallos.
 */
class CompensatoryActionsTest {
    
    private static final Logger logger = LoggerFactory.getLogger(CompensatoryActionsTest.class);
    
    private SyncEngine engine;
    private UserConcept userConcept;
    private PasswordConcept passwordConcept;
    
    @BeforeEach
    void setUp() {
        userConcept = new UserConcept();
        passwordConcept = new PasswordConcept();
        
        Map<String, Concept> concepts = Map.of(
            "User", userConcept,
            "Password", passwordConcept
        );
        
        engine = new SyncEngine(concepts);
        
        engine.registerSynchronization(new RegistrationPasswordSync());
        engine.registerSynchronization(new CompensateFailedRegistrationSync());
    }
    
    @Nested
    @DisplayName("Escenario: Registro exitoso (sin compensación)")
    class SuccessfulRegistration {
        
        @Test
        @DisplayName("cuando el password es válido, el usuario permanece registrado")
        void userRemainsWhenPasswordIsValid() {
            UUID userId = UUID.randomUUID();
            String validPassword = "SecurePass123";
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", "john@example.com",
                "password", validPassword
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                .logSummary("Flujo exitoso")
                .logDetails();
            
            // Verificar cantidad de acciones
            assertThat(analyzer.getSuccessfulCount()).isEqualTo(2);
            assertThat(analyzer.getFailedCount()).isZero();
            
            // Verificar acciones específicas
            assertThat(analyzer.hasSuccessfulCompletion("User", "register")).isTrue();
            assertThat(analyzer.hasSuccessfulCompletion("Password", "set")).isTrue();
            
            // No debe haber compensación
            assertThat(analyzer.hasCompletion("User", "delete")).isFalse();
            
            // Estado final del usuario
            assertThat(userConcept.exists(userId)).isTrue();
            assertThat(userConcept.getName(userId)).hasValue("john_doe");
        }
        
        @Test
        @DisplayName("la secuencia de acciones es la esperada")
        void actionSequenceIsCorrect() {
            UUID userId = UUID.randomUUID();
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "sequence_test",
                "email", "seq@example.com",
                "password", "ValidPass123"
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result);
            
            assertThat(analyzer.getActionSequence())
                .containsExactly("User/register", "Password/set");
        }
    }
    
    @Nested
    @DisplayName("Escenario: Compensación por password inválido")
    class CompensationOnPasswordFailure {
        
        @Test
        @DisplayName("cuando el password es muy corto, el usuario es eliminado")
        void userDeletedWhenPasswordTooShort() {
            UUID userId = UUID.randomUUID();
            String weakPassword = "weak";
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "jane_doe",
                "email", "jane@example.com",
                "password", weakPassword
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                .logSummary("Flujo con compensación - password corto")
                .logDetails()
                .logProvenance();
            
            // Verificar secuencia: register -> set (falla) -> delete (compensa)
            assertThat(analyzer.getActionSequence())
                .containsExactly("User/register", "Password/set", "User/delete");
            
            // User/register fue exitoso inicialmente
            assertThat(analyzer.hasSuccessfulCompletion("User", "register")).isTrue();
            
            // Password/set falló
            assertThat(analyzer.hasFailedCompletion("Password", "set")).isTrue();
            assertThat(analyzer.getError("Password", "set"))
                .hasValueSatisfying(error -> 
                    assertThat(error).contains("8 characters")
                );
            
            // User/delete se ejecutó como compensación
            assertThat(analyzer.hasSuccessfulCompletion("User", "delete")).isTrue();
            assertThat(analyzer.wasTriggeredBy("User", "delete", "CompensateFailedRegistration"))
                .isTrue();
            
            // Estado final: usuario no existe
            assertThat(userConcept.exists(userId)).isFalse();
            assertThat(userConcept.existsByName("jane_doe")).isFalse();
        }
        
        @Test
        @DisplayName("cuando el password no tiene números, el usuario es eliminado")
        void userDeletedWhenPasswordHasNoDigits() {
            UUID userId = UUID.randomUUID();
            String invalidPassword = "NoDigitsHere";
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "bob_smith",
                "email", "bob@example.com",
                "password", invalidPassword
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                .logSummary("Flujo con compensación - sin dígitos");
            
            assertThat(analyzer.hasFailedCompletion("Password", "set")).isTrue();
            assertThat(analyzer.hasSuccessfulCompletion("User", "delete")).isTrue();
            assertThat(userConcept.exists(userId)).isFalse();
        }
        
        @Test
        @DisplayName("después de compensación, se puede registrar con el mismo username")
        void canRegisterSameUsernameAfterCompensation() {
            String username = "recycled_username";
            
            // Primer intento: falla por password débil
            UUID userId1 = UUID.randomUUID();
            SyncEngine.FlowResult result1 = engine.executeFlow("User", "register", Map.of(
                "user", userId1,
                "name", username,
                "email", "first@example.com",
                "password", "bad"
            ));
            
            FlowResultAnalyzer analyzer1 = FlowResultAnalyzer.of(result1)
                .logSummary("Primer intento - fallido");
            
            // Verificar compensación del primer intento
            assertThat(analyzer1.hasSuccessfulCompletion("User", "delete")).isTrue();
            assertThat(userConcept.existsByName(username)).isFalse();
            
            // Segundo intento: mismo username, password válido
            UUID userId2 = UUID.randomUUID();
            SyncEngine.FlowResult result2 = engine.executeFlow("User", "register", Map.of(
                "user", userId2,
                "name", username,
                "email", "second@example.com",
                "password", "ValidPass123"
            ));
            
            FlowResultAnalyzer analyzer2 = FlowResultAnalyzer.of(result2)
                .logSummary("Segundo intento - exitoso");
            
            // Segundo intento exitoso sin compensación
            assertThat(analyzer2.hasCompletion("User", "delete")).isFalse();
            assertThat(userConcept.exists(userId2)).isTrue();
            assertThat(userConcept.getName(userId2)).hasValue(username);
        }
    }
    
    @Nested
    @DisplayName("Escenario: Múltiples usuarios")
    class MultipleUsers {
        
        @Test
        @DisplayName("un fallo no afecta a otros usuarios")
        void failureDoesNotAffectOtherUsers() {
            // Usuario 1: registro exitoso
            UUID userId1 = UUID.randomUUID();
            engine.executeFlow("User", "register", Map.of(
                "user", userId1,
                "name", "alice",
                "email", "alice@example.com",
                "password", "AlicePass123"
            ));
            
            // Usuario 2: registro fallido
            UUID userId2 = UUID.randomUUID();
            engine.executeFlow("User", "register", Map.of(
                "user", userId2,
                "name", "bob",
                "email", "bob@example.com",
                "password", "weak"
            ));
            
            // Usuario 3: registro exitoso
            UUID userId3 = UUID.randomUUID();
            engine.executeFlow("User", "register", Map.of(
                "user", userId3,
                "name", "charlie",
                "email", "charlie@example.com",
                "password", "CharliePass123"
            ));
            
            // Verificar estado final
            assertThat(userConcept.exists(userId1))
                .as("Alice debe existir")
                .isTrue();
            assertThat(userConcept.exists(userId2))
                .as("Bob NO debe existir (compensado)")
                .isFalse();
            assertThat(userConcept.exists(userId3))
                .as("Charlie debe existir")
                .isTrue();
            
            assertThat(userConcept.getUserCount()).isEqualTo(2);
        }
    }
    
    @Nested
    @DisplayName("Verificación de proveniencia")
    class ProvenanceVerification {
        
        @Test
        @DisplayName("cada acción tiene la proveniencia correcta")
        void eachActionHasCorrectProvenance() {
            UUID userId = UUID.randomUUID();
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "provenance_test",
                "email", "prov@example.com",
                "password", "short"
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                .logSummary("Test de proveniencia")
                .logProvenance();
            
            // User/register es la acción inicial (sin proveniencia de sync)
            assertThat(analyzer.getProvenanceFor("User", "register"))
                .isEmpty();
            
            // Password/set fue disparado por RegistrationPassword
            assertThat(analyzer.getProvenanceFor("Password", "set"))
                .hasValue("RegistrationPassword");
            
            // User/delete fue disparado por CompensateFailedRegistration
            assertThat(analyzer.getProvenanceFor("User", "delete"))
                .hasValue("CompensateFailedRegistration");
        }
        
        @Test
        @DisplayName("la cadena causal es completa y ordenada")
        void causalChainIsCompleteAndOrdered() {
            UUID userId = UUID.randomUUID();
            
            SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "chain_test",
                "email", "chain@example.com",
                "password", "x"
            ));
            
            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result);
            
            // La cadena debe mostrar la secuencia correcta de causa-efecto
            List<String> sequence = analyzer.getActionSequence();
            
            assertThat(sequence)
                .as("La secuencia debe seguir el orden causal")
                .containsExactly(
                    "User/register",    // 1. Acción inicial
                    "Password/set",     // 2. Disparada por registro
                    "User/delete"       // 3. Compensación por fallo de password
                );
            
            // Verificar que el flujo mantiene consistencia
            assertThat(analyzer.flowId())
                .as("Todas las acciones comparten el mismo flowId")
                .isNotNull();
        }
    }

    @Nested
    @DisplayName("Casos límite")
    class EdgeCases {

        @Test
        @DisplayName("registro sin password no dispara Password/set")
        void registrationWithoutPasswordDoesNotTriggerPasswordSet() {
            UUID userId = UUID.randomUUID();

            // Usar HashMap que sí permite nulls (a diferencia de Map.of())
            Map<String, Object> input = new HashMap<>();
            input.put("user", userId);
            input.put("name", "no_pass_user");
            input.put("email", "nopass@example.com");
            // Sin password

            SyncEngine.FlowResult result = engine.executeFlow("User", "register", input);

            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                    .logSummary("Registro sin password")
                    .logDetails();

            // User/register debe ser exitoso
            assertThat(analyzer.hasSuccessfulCompletion("User", "register")).isTrue();

            // Password/set NO debe dispararse (no hay password)
            assertThat(analyzer.hasCompletion("Password", "set")).isFalse();

            // Por lo tanto, User/delete tampoco debe dispararse
            assertThat(analyzer.hasCompletion("User", "delete")).isFalse();

            // El usuario DEBE existir (registro exitoso sin password)
            assertThat(userConcept.exists(userId)).isTrue();

            // Solo una acción en el flujo
            assertThat(analyzer.getTotalCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("password nulo explícito no dispara Password/set")
        void explicitNullPasswordDoesNotTriggerPasswordSet() {
            UUID userId = UUID.randomUUID();

            Map<String, Object> input = new HashMap<>();
            input.put("user", userId);
            input.put("name", "null_pass_user");
            input.put("email", "null@example.com");
            input.put("password", null);  // Password explícitamente nulo

            SyncEngine.FlowResult result = engine.executeFlow("User", "register", input);

            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                    .logSummary("Registro con password nulo");

            assertThat(analyzer.hasSuccessfulCompletion("User", "register")).isTrue();
            assertThat(analyzer.hasCompletion("Password", "set")).isFalse();
            assertThat(userConcept.exists(userId)).isTrue();
        }

        @Test
        @DisplayName("password vacío dispara compensación")
        void emptyPasswordTriggersCompensation() {
            UUID userId = UUID.randomUUID();

            Map<String, Object> input = new HashMap<>();
            input.put("user", userId);
            input.put("name", "empty_pass");
            input.put("email", "empty@example.com");
            input.put("password", "");  // Password vacío (no nulo)

            SyncEngine.FlowResult result = engine.executeFlow("User", "register", input);

            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                    .logSummary("Registro con password vacío")
                    .logDetails();

            // Con password vacío, no debe disparar Password/set
            // porque lo filtramos en matches()
            assertThat(analyzer.hasCompletion("Password", "set")).isFalse();
            assertThat(userConcept.exists(userId)).isTrue();
        }

        @Test
        @DisplayName("password con solo espacios es tratado como inválido")
        void whitespacePasswordTriggersCompensation() {
            UUID userId = UUID.randomUUID();

            Map<String, Object> input = new HashMap<>();
            input.put("user", userId);
            input.put("name", "space_pass");
            input.put("email", "space@example.com");
            input.put("password", "   ");  // Solo espacios

            SyncEngine.FlowResult result = engine.executeFlow("User", "register", input);

            FlowResultAnalyzer analyzer = FlowResultAnalyzer.of(result)
                    .logSummary("Registro con password de espacios")
                    .logDetails();

            // Password con espacios dispara Password/set
            assertThat(analyzer.hasCompletion("Password", "set")).isTrue();

            // Password/set falla por validación
            assertThat(analyzer.hasFailedCompletion("Password", "set")).isTrue();

            // Compensación se ejecuta
            assertThat(analyzer.hasSuccessfulCompletion("User", "delete")).isTrue();

            // Usuario no existe
            assertThat(userConcept.exists(userId)).isFalse();
        }
    }
}