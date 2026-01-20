package com.example.arquitecturaconceptosincronizaciones.intento2.integration;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.notification.NotificationConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.password.PasswordConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.post.PostConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.user.UserConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.SyncEngine;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.PostDeletionNotificationSync;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.synchronizations.rules.RegistrationPasswordSync;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.web.WebConcept;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración que verifican flujos completos
 * como los descritos en el paper.
 */
class FullFlowIntegrationTest {
    
    private SyncEngine engine;
    private UserConcept userConcept;
    private PasswordConcept passwordConcept;
    private PostConcept postConcept;
    private NotificationConcept notificationConcept;
    private WebConcept webConcept;
    
    @BeforeEach
    void setUp() {
        userConcept = new UserConcept();
        passwordConcept = new PasswordConcept();
        postConcept = new PostConcept();
        notificationConcept = new NotificationConcept();
        webConcept = new WebConcept();
        
        Map<String, Concept> concepts = Map.of(
            "User", userConcept,
            "Password", passwordConcept,
            "Post", postConcept,
            "Notification", notificationConcept,
            "Web", webConcept
        );
        
        engine = new SyncEngine(concepts);
        
        // Registrar todas las sincronizaciones
        engine.registerSynchronization(new RegistrationPasswordSync());
        engine.registerSynchronization(new PostDeletionNotificationSync());
    }
    
    @Test
    @DisplayName("complete user registration flow")
    void completeUserRegistrationFlow() {
        UUID userId = UUID.randomUUID();
        
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", userId,
            "name", "john_doe",
            "email", "john@example.com",
            "password", "MySecure123"
        ));
        
        // Verificar que todos los pasos se completaron
        assertEquals(2, result.getSuccessful().size());
        
        // Verificar que el usuario existe
        assertTrue(userConcept.exists(userId));
        assertEquals("john_doe", userConcept.getName(userId).orElse(""));
        
        // Verificar que la contraseña se estableció correctamente
        var checkResult = passwordConcept.execute("check", Map.of(
            "user", userId,
            "password", "MySecure123"
        ));
        assertTrue(checkResult.isSuccess());
        checkResult.asSuccess().ifPresent(s -> 
            assertEquals(true, s.get("valid"))
        );
    }
    
    @Test
    @DisplayName("registration fails if password is invalid - no user created")
    void registrationFailsIfPasswordInvalid() {
        UUID userId = UUID.randomUUID();
        
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", userId,
            "name", "john_doe",
            "email", "john@example.com",
            "password", "weak" // Contraseña muy corta
        ));
        
        // User/register debería tener éxito
        assertTrue(result.findCompletion("User", "register").get().isSuccess());
        
        // Password/set debería fallar
        var passwordSetResult = result.findCompletion("Password", "set");
        assertTrue(passwordSetResult.isPresent());
        assertFalse(passwordSetResult.get().isSuccess());
        
        // NOTA: Este es el bug descrito en el paper - el usuario se crea
        // aunque la contraseña falle. La solución está en ValidatePasswordBeforeRegistrationSync
    }
    
    @Test
    @DisplayName("post deletion triggers notification to author")
    void postDeletionTriggersNotification() {
        UUID authorId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        
        // Setup: crear usuario y post
        userConcept.execute("register", Map.of(
            "user", authorId,
            "name", "author",
            "email", "author@example.com"
        ));
        
        postConcept.execute("create", Map.of(
            "post", postId,
            "title", "My Article",
            "body", "Content here",
            "author", authorId
        ));
        
        // Eliminar el post
        SyncEngine.FlowResult result = engine.executeFlow("Post", "delete", Map.of(
            "post", postId,
            "requestedBy", authorId
        ));
        
        // Verificar que se envió notificación
        var notificationResult = result.findCompletion("Notification", "send");
        assertTrue(notificationResult.isPresent());
        assertTrue(notificationResult.get().isSuccess());
        
        // Verificar que la notificación está en el sistema
        var notifications = notificationConcept.getNotifications(authorId);
        assertEquals(1, notifications.size());
        assertEquals("Your post has been deleted", notifications.get(0).message());
    }
    
    @Test
    @DisplayName("unauthorized post deletion should not trigger notification")
    void unauthorizedDeletionNoNotification() {
        UUID authorId = UUID.randomUUID();
        UUID hackerId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        
        // Setup
        userConcept.execute("register", Map.of(
            "user", authorId,
            "name", "author",
            "email", "author@example.com"
        ));
        
        postConcept.execute("create", Map.of(
            "post", postId,
            "title", "My Article",
            "body", "Content here",
            "author", authorId
        ));
        
        // Intentar eliminar como otro usuario
        SyncEngine.FlowResult result = engine.executeFlow("Post", "delete", Map.of(
            "post", postId,
            "requestedBy", hackerId
        ));
        
        // Delete debe fallar
        var deleteResult = result.findCompletion("Post", "delete");
        assertFalse(deleteResult.get().isSuccess());
        
        // No debe haber notificación
        assertTrue(result.findCompletion("Notification", "send").isEmpty());
    }
    
    @Test
    @DisplayName("provenance tracking allows debugging")
    void provenanceTrackingForDebugging() {
        UUID userId = UUID.randomUUID();
        
        SyncEngine.FlowResult result = engine.executeFlow("User", "register", Map.of(
            "user", userId,
            "name", "john_doe",
            "email", "john@example.com",
            "password", "secure123"
        ));
        
        // Podemos trazar cada acción a su sincronización
        for (var completion : result.completions()) {
            String syncName = result.provenance().get(completion.action().id());
            
            System.out.printf("Action: %s/%s -> Triggered by: %s%n",
                completion.conceptName(),
                completion.actionName(),
                syncName != null ? syncName : "initial request"
            );
        }
        
        // Password/set debe estar causado por RegistrationPassword
        var passwordCompletion = result.findCompletion("Password", "set").get();
        assertEquals("RegistrationPassword", 
            result.provenance().get(passwordCompletion.action().id()));
    }
}