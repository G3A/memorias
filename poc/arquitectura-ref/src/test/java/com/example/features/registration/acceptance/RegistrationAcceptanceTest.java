package com.example.features.registration.acceptance;

import com.example.features.registration.application.concepts.PasswordConcept;
import com.example.features.registration.application.concepts.UserConcept;
import com.example.features.registration.application.syncs.CompensateFailedRegistrationSync;
import com.example.features.registration.application.syncs.RegistrationPasswordSync;
import com.example.features.registration.domain.services.PasswordHasher;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryPasswordRepository;
import com.example.features.registration.infrastructure.persistence.inmemory.InMemoryUserRepository;
import com.example.features.registration.infrastructure.services.FakeEmailService;
import com.example.shared.FlowTestHelper;
import com.example.shared.application.SyncEngine;
import com.example.shared.domain.Concept;
import org.junit.jupiter.api.*;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Feature: Registro de Usuario")
class RegistrationAcceptanceTest {
    
    private SyncEngine engine;
    private UserConcept userConcept;
    private PasswordConcept passwordConcept;
    
    // Repositorios (para verificaciones)
    private InMemoryUserRepository userRepository;
    private InMemoryPasswordRepository passwordRepository;
    private FakeEmailService emailService;
    
    @BeforeEach
    void setUp() {
        // Configurar infraestructura
        userRepository = new InMemoryUserRepository();
        passwordRepository = new InMemoryPasswordRepository();
        emailService = new FakeEmailService();
        
        // Crear concepts con dependencias inyectadas
        userConcept = new UserConcept(userRepository, emailService);
        passwordConcept = new PasswordConcept(passwordRepository, new PasswordHasher());
        
        // Configurar engine
        Map<String, Concept> concepts = Map.of(
            "User", userConcept,
            "Password", passwordConcept
        );
        
        engine = new SyncEngine(concepts);
        engine.registerSynchronization(new RegistrationPasswordSync());
        engine.registerSynchronization(new CompensateFailedRegistrationSync());
    }
    
    @Nested
    @DisplayName("AC-1: Registro exitoso")
    class AC1_RegistroExitoso {
        
        @Test
        @DisplayName("""
            DADO que soy un visitante nuevo
            CUANDO me registro con datos válidos
            ENTONCES mi cuenta es creada
            Y mi contraseña es almacenada de forma segura
            Y recibo un email de bienvenida
            """)
        void registroExitosoCompleto() {
            // GIVEN
            UUID userId = UUID.randomUUID();
            String email = "john@example.com";
            
            // WHEN
            var result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", "john_doe",
                "email", email,
                "password", "SecurePass123"
            ));
            
            FlowTestHelper helper = FlowTestHelper.of(result)
                .logSummary("AC-1: Registro exitoso")
                .logDetails();
            
            // THEN - cuenta creada
            assertThat(helper.hasSuccessfulCompletion("User", "register")).isTrue();
            assertThat(userConcept.exists(userId)).isTrue();
            
            // AND - contraseña almacenada
            assertThat(helper.hasSuccessfulCompletion("Password", "set")).isTrue();
            assertThat(passwordRepository.existsByUserId(
                new com.example.features.registration.domain.model.UserId(userId)
            )).isTrue();
            
            // AND - email enviado
            assertThat(emailService.wasEmailSent("WELCOME", 
                com.example.features.registration.domain.model.Email.of(email)
            )).isTrue();
        }
    }
    
    @Nested
    @DisplayName("AC-2: Password seguro requerido")
    class AC2_PasswordSeguro {
        
        @Test
        @DisplayName("""
            DADO que intento registrarme con password débil
            CUANDO el registro se procesa
            ENTONCES la cuenta es eliminada (compensación)
            Y el username queda disponible
            """)
        void compensacionPorPasswordDebil() {
            // GIVEN
            UUID userId = UUID.randomUUID();
            String username = "weak_pass_user";
            
            // WHEN
            var result = engine.executeFlow("User", "register", Map.of(
                "user", userId,
                "name", username,
                "email", "weak@example.com",
                "password", "weak"
            ));
            
            FlowTestHelper helper = FlowTestHelper.of(result)
                .logSummary("AC-2: Compensación por password débil")
                .logDetails();
            
            // THEN - secuencia correcta
            assertThat(helper.getActionSequence())
                .containsExactly("User/register", "Password/set", "User/delete");
            
            // AND - usuario eliminado
            assertThat(userConcept.exists(userId)).isFalse();
            assertThat(userConcept.existsByUsername(username)).isFalse();
            
            // AND - proveniencia correcta
            assertThat(helper.wasTriggeredBy("User", "delete", "CompensateFailedRegistration"))
                .isTrue();
        }
    }
}