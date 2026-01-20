package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.conceptos;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor.ActionOutput;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor.Concept;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Concepto: User
// Propósito: Gestionar identidad básica (nombre, email, id)
public class UserConcept implements Concept {
    // Estado interno (simulando base de datos)
    private Map<String, Map<String, Object>> users = new HashMap<>();

    @Override
    public String getName() { return "User"; }

    @Override
    public ActionOutput execute(String action, Map<String, Object> args) {
        if ("register".equals(action)) {
            String username = (String) args.get("username");
            String email = (String) args.get("email");
            
            // Simular validación
            if (users.values().stream().anyMatch(u -> u.get("email").equals(email))) {
                return new ActionOutput(null, "Email ya existe");
            }

            String userId = UUID.randomUUID().toString();
            Map<String, Object> newUser = Map.of("id", userId, "username", username, "email", email);
            users.put(userId, newUser);

            // Retornamos solo lo relevante del concepto User
            return new ActionOutput(Map.of("userId", userId), null);
        }
        return new ActionOutput(null, "Acción desconocida");
    }
}

