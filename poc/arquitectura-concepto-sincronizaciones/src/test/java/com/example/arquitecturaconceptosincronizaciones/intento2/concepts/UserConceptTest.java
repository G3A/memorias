package com.example.arquitecturaconceptosincronizaciones.intento2.concepts;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.user.UserConcept;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserConceptTest {
    
    private UserConcept userConcept;
    
    @BeforeEach
    void setUp() {
        userConcept = new UserConcept();
    }
    
    @Nested
    @DisplayName("register action")
    class RegisterAction {
        
        @Test
        @DisplayName("should register a new user successfully")
        void shouldRegisterNewUser() {
            UUID userId = UUID.randomUUID();
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", "john@example.com"
            ));
            
            assertTrue(result.isSuccess());
            result.asSuccess().ifPresent(success -> 
                assertEquals(userId, success.get("user"))
            );
        }
        
        @Test
        @DisplayName("should fail when name is empty")
        void shouldFailWhenNameIsEmpty() {
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "",
                "email", "john@example.com"
            ));
            
            assertFalse(result.isSuccess());
            result.asFailure().ifPresent(failure ->
                assertEquals("Name is required", failure.error())
            );
        }
        
        @Test
        @DisplayName("should fail when email is invalid")
        void shouldFailWhenEmailIsInvalid() {
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "john_doe",
                "email", "invalid-email"
            ));
            
            assertFalse(result.isSuccess());
            result.asFailure().ifPresent(failure ->
                assertEquals("Valid email is required", failure.error())
            );
        }
        
        @Test
        @DisplayName("should fail when username already exists")
        void shouldFailWhenUsernameExists() {
            UUID user1 = UUID.randomUUID();
            UUID user2 = UUID.randomUUID();
            
            userConcept.execute("register", Map.of(
                "user", user1,
                "name", "john_doe",
                "email", "john@example.com"
            ));
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", user2,
                "name", "john_doe",
                "email", "other@example.com"
            ));
            
            assertFalse(result.isSuccess());
            result.asFailure().ifPresent(failure ->
                assertEquals("Username already exists", failure.error())
            );
        }
        
        @Test
        @DisplayName("should fail when email already exists")
        void shouldFailWhenEmailExists() {
            UUID user1 = UUID.randomUUID();
            UUID user2 = UUID.randomUUID();
            
            userConcept.execute("register", Map.of(
                "user", user1,
                "name", "john_doe",
                "email", "john@example.com"
            ));
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", user2,
                "name", "jane_doe",
                "email", "john@example.com"
            ));
            
            assertFalse(result.isSuccess());
            result.asFailure().ifPresent(failure ->
                assertEquals("Email already exists", failure.error())
            );
        }
    }
    
    @Nested
    @DisplayName("operational principle")
    class OperationalPrinciple {
        
        @Test
        @DisplayName("after register, user can be found by email")
        void afterRegisterUserCanBeFoundByEmail() {
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            String name = "john_doe";
            
            // after register [] => [ user: x ]
            ActionResult registerResult = userConcept.execute("register", Map.of(
                "user", userId,
                "name", name,
                "email", email
            ));
            assertTrue(registerResult.isSuccess());
            
            // then findByEmail [ email: email ] => [ user: x ; name: name ]
            ActionResult findResult = userConcept.execute("findByEmail", Map.of(
                "email", email
            ));
            
            assertTrue(findResult.isSuccess());
            findResult.asSuccess().ifPresent(success -> {
                assertEquals(userId, success.get("user"));
                assertEquals(name, success.get("name"));
                assertEquals(email, success.get("email"));
            });
        }
    }
}