package com.example.arquitecturaconceptosincronizaciones.intento2.synchronizations;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.notification.NotificationConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.password.PasswordConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.post.PostConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.user.UserConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.ActionCompletion;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncEngine;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.PostDeletionNotificationSync;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.RegistrationPasswordSync;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SyncEngineTest {
    
    private SyncEngine engine;
    private UserConcept userConcept;
    private PasswordConcept passwordConcept;
    private PostConcept postConcept;
    private NotificationConcept notificationConcept;
    
    @BeforeEach
    void setUp() {
        userConcept = new UserConcept();
        passwordConcept = new PasswordConcept();
        postConcept = new PostConcept();
        notificationConcept = new NotificationConcept();
        
        Map<String, Concept> concepts = Map.of(
            "User", userConcept,
            "Password", passwordConcept,
            "Post", postConcept,
            "Notification", notificationConcept
        );
        
        engine = new SyncEngine(concepts);
    }
    
    @Test
    @DisplayName("should execute single action without synchronizations")
    void shouldExecuteSingleAction() {
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", UUID.randomUUID(),
            "name", "john_doe",
            "email", "john@example.com"
        ));
        
        assertEquals(1, result.completions().size());
        assertTrue(result.completions().get(0).isSuccess());
    }
    
    @Test
    @DisplayName("should trigger password set after user registration")
    void shouldTriggerPasswordSetAfterRegistration() {
        // Registrar la sincronización
        engine.registerSynchronization(new RegistrationPasswordSync());
        
        UUID userId = UUID.randomUUID();
        
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", userId,
            "name", "john_doe",
            "email", "john@example.com",
            "password", "secure123"
        ));
        
        // Debe haber 2 completions: User/register y Password/set
        assertEquals(2, result.completions().size());
        
        // Verificar que Password/set se ejecutó
        assertTrue(result.findCompletion("Password", "set").isPresent());
        assertTrue(result.findCompletion("Password", "set").get().isSuccess());
        
        // Verificar proveniencia
        ActionCompletion passwordCompletion = result.findCompletion("Password", "set").get();
        assertEquals("RegistrationPassword", result.provenance().get(passwordCompletion.action().id()));
    }
    
    @Test
    @DisplayName("should not trigger password set if registration fails")
    void shouldNotTriggerPasswordSetIfRegistrationFails() {
        engine.registerSynchronization(new RegistrationPasswordSync());
        
        // Primero registrar un usuario
        engine.executeFlow("User", "register", Map.of(
            "user", UUID.randomUUID(),
            "name", "john_doe",
            "email", "john@example.com",
            "password", "secure123"
        ));
        
        // Intentar registrar con mismo email (debe fallar)
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", UUID.randomUUID(),
            "name", "jane_doe",
            "email", "john@example.com", // Email duplicado
            "password", "secure456"
        ));
        
        // Solo debe haber 1 completion fallido
        assertEquals(1, result.completions().size());
        assertFalse(result.completions().get(0).isSuccess());
        
        // No debe haber Password/set
        assertTrue(result.findCompletion("Password", "set").isEmpty());
    }
    
    @Test
    @DisplayName("should send notification when post is deleted")
    void shouldSendNotificationOnPostDelete() {
        engine.registerSynchronization(new PostDeletionNotificationSync());
        
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        
        // Crear el post directamente (sin usar sincronizaciones para simplificar)
        postConcept.execute("create", Map.of(
            "post", postId,
            "title", "My Post",
            "body", "Post content",
            "author", userId
        ));
        
        // Eliminar el post
        SyncEngine.FlowResult result = engine.executeFlow("Post", "delete", Map.of(
            "post", postId,
            "requestedBy", userId
        ));
        
        // Debe haber 2 completions: Post/delete y Notification/send
        assertEquals(2, result.completions().size());
        
        // Verificar que la notificación se envió
        assertTrue(result.findCompletion("Notification", "send").isPresent());
        assertTrue(result.findCompletion("Notification", "send").get().isSuccess());
    }
    
    @Test
    @DisplayName("should track flow id across all actions")
    void shouldTrackFlowIdAcrossActions() {
        engine.registerSynchronization(new RegistrationPasswordSync());
        
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", UUID.randomUUID(),
            "name", "john_doe",
            "email", "john@example.com",
            "password", "secure123"
        ));
        
        UUID flowId = result.flowId();
        
        // Todas las acciones deben tener el mismo flow ID
        for (ActionCompletion completion : result.completions()) {
            assertEquals(flowId, completion.action().flowId());
        }
    }
}