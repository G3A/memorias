package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.notification;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Concept Notification
 * Purpose: Enviar y almacenar notificaciones para usuarios
 */
public class NotificationConcept implements Concept {
    
    public record Notification(UUID id, UUID recipient, String message, Instant createdAt, boolean read) {}
    
    private final Map<UUID, List<Notification>> userNotifications = new ConcurrentHashMap<>();
    
    @Override
    public String getName() {
        return "Notification";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "send" -> send(input);
            case "markRead" -> markRead(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult send(Map<String, Object> input) {
        UUID recipient = (UUID) input.get("recipient");
        String message = (String) input.get("message");
        
        if (recipient == null) {
            return new ActionResult.Failure("Recipient is required");
        }
        if (message == null || message.isBlank()) {
            return new ActionResult.Failure("Message is required");
        }
        
        Notification notification = new Notification(
            UUID.randomUUID(), 
            recipient, 
            message, 
            Instant.now(), 
            false
        );
        
        userNotifications
            .computeIfAbsent(recipient, k -> new CopyOnWriteArrayList<>())
            .add(notification);
        
        return new ActionResult.Success(Map.of("notification", notification.id()));
    }
    
    private ActionResult markRead(Map<String, Object> input) {
        UUID notificationId = (UUID) input.get("notification");
        // Implementación simplificada
        return new ActionResult.Success(Map.of("notification", notificationId));
    }
    
    public List<Notification> getNotifications(UUID userId) {
        return userNotifications.getOrDefault(userId, List.of());
    }
}