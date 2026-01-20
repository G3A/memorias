package com.example.arquitecturaconceptosincronizaciones.intento2.concepts;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.password.PasswordConcept;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PasswordConceptTest {
    
    private PasswordConcept passwordConcept;
    
    @BeforeEach
    void setUp() {
        passwordConcept = new PasswordConcept();
    }
    
    @Nested
    @DisplayName("validate action")
    class ValidateAction {
        
        @Test
        @DisplayName("should accept valid password")
        void shouldAcceptValidPassword() {
            ActionResult result = passwordConcept.execute("validate", Map.of(
                "password", "SecurePass123"
            ));
            
            assertTrue(result.isSuccess());
        }
        
        @Test
        @DisplayName("should reject short password")
        void shouldRejectShortPassword() {
            ActionResult result = passwordConcept.execute("validate", Map.of(
                "password", "Short1"
            ));
            
            assertFalse(result.isSuccess());
            result.asFailure().ifPresent(failure ->
                assertTrue(failure.error().contains("8 characters"))
            );
        }
        
        @Test
        @DisplayName("should reject password without digits")
        void shouldRejectPasswordWithoutDigits() {
            ActionResult result = passwordConcept.execute("validate", Map.of(
                "password", "NoDigitsHere"
            ));
            
            assertFalse(result.isSuccess());
        }
        
        @Test
        @DisplayName("should reject password without letters")
        void shouldRejectPasswordWithoutLetters() {
            ActionResult result = passwordConcept.execute("validate", Map.of(
                "password", "12345678"
            ));
            
            assertFalse(result.isSuccess());
        }
    }
    
    @Nested
    @DisplayName("operational principle")
    class OperationalPrinciple {
        
        @Test
        @DisplayName("after set with 'secret123', check with same password returns true")
        void afterSetCheckWithCorrectPasswordReturnsTrue() {
            UUID userId = UUID.randomUUID();
            String password = "secret123";
            
            // after set [ user: x ; password: "secret123" ] => [ user: x ]
            ActionResult setResult = passwordConcept.execute("set", Map.of(
                "user", userId,
                "password", password
            ));
            assertTrue(setResult.isSuccess());
            
            // then check [ user: x ; password: "secret123" ] => [ valid: true ]
            ActionResult checkResult = passwordConcept.execute("check", Map.of(
                "user", userId,
                "password", password
            ));
            
            assertTrue(checkResult.isSuccess());
            checkResult.asSuccess().ifPresent(success ->
                assertEquals(true, success.get("valid"))
            );
        }
        
        @Test
        @DisplayName("after set with 'secret123', check with 'wrong' returns false")
        void afterSetCheckWithWrongPasswordReturnsFalse() {
            UUID userId = UUID.randomUUID();
            
            passwordConcept.execute("set", Map.of(
                "user", userId,
                "password", "secret123"
            ));
            
            ActionResult checkResult = passwordConcept.execute("check", Map.of(
                "user", userId,
                "password", "wrongpass"
            ));
            
            assertTrue(checkResult.isSuccess());
            checkResult.asSuccess().ifPresent(success ->
                assertEquals(false, success.get("valid"))
            );
        }
    }
}