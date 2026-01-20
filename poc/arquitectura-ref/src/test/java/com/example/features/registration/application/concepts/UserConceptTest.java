package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.ports.EmailService;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryUserRepository;
import com.example.features.registration.infrastructure.services.FakeEmailService;
import com.example.shared.domain.ActionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("UserConcept")
class UserConceptTest {
    
    private UserConcept userConcept;
    private InMemoryUserRepository userRepository;
    private FakeEmailService emailService;
    
    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        emailService = new FakeEmailService();
        userConcept = new UserConcept(userRepository, emailService);
    }
    
    @Nested
    @DisplayName("register action")
    class RegisterAction {
        
        @Test
        @DisplayName("debe registrar usuario y enviar email de bienvenida")
        void shouldRegisterUserAndSendWelcomeEmail() {
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", email
            ));
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(userConcept.exists(userId)).isTrue();
            assertThat(emailService.wasEmailSent("WELCOME", 
                com.example.features.registration.domain.model.Email.of(email))).isTrue();
        }
        
        @Test
        @DisplayName("debe fallar con username inválido")
        void shouldFailWithInvalidUsername() {
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "ab",  // Muy corto
                "email", "test@example.com"
            ));
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.asFailure())
                .hasValueSatisfying(f -> 
                    assertThat(f.error()).contains("3 characters")
                );
        }
        
        @Test
        @DisplayName("debe fallar con email duplicado")
        void shouldFailWithDuplicateEmail() {
            userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "first_user",
                "email", "duplicate@example.com"
            ));
            
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "second_user",
                "email", "duplicate@example.com"
            ));
            
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.asFailure())
                .hasValueSatisfying(f -> 
                    assertThat(f.error()).isEqualTo("Email already exists")
                );
        }
    }
    
    @Nested
    @DisplayName("delete action")
    class DeleteAction {
        
        @Test
        @DisplayName("debe eliminar usuario existente")
        void shouldDeleteExistingUser() {
            UUID userId = UUID.randomUUID();
            userConcept.execute("register", Map.of(
                "user", userId,
                "name", "to_delete",
                "email", "delete@example.com"
            ));
            
            ActionResult result = userConcept.execute("delete", Map.of("user", userId));
            
            assertThat(result.isSuccess()).isTrue();
            assertThat(userConcept.exists(userId)).isFalse();
        }
        
        @Test
        @DisplayName("debe liberar username después de eliminar")
        void shouldFreeUsernameAfterDelete() {
            UUID userId = UUID.randomUUID();
            userConcept.execute("register", Map.of(
                "user", userId,
                "name", "recyclable",
                "email", "recycle@example.com"
            ));
            
            userConcept.execute("delete", Map.of("user", userId));
            
            // Ahora podemos registrar con el mismo username
            ActionResult result = userConcept.execute("register", Map.of(
                "user", UUID.randomUUID(),
                "name", "recyclable",
                "email", "new@example.com"
            ));
            
            assertThat(result.isSuccess()).isTrue();
        }
    }
}