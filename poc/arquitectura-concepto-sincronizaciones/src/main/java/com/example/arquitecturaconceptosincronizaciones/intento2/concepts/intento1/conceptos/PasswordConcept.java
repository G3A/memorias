package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.conceptos;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor.ActionOutput;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor.Concept;

import java.util.HashMap;
import java.util.Map;

// Concepto: Password
// Propósito: Gestionar credenciales
public class PasswordConcept implements Concept {
    private Map<String, String> passwords = new HashMap<>();

    @Override
    public String getName() {
        return "Password";
    }

    @Override
    public ActionOutput execute(String action, Map<String, Object> args) {
        if ("set".equals(action)) {
            String userId = (String) args.get("userId");
            String password = (String) args.get("password");

            // Lógica interna (hash, salt, etc.)
            passwords.put(userId, "hashed_" + password);

            return new ActionOutput(Map.of("status", "set_success"), null);
        }
        return new ActionOutput(null, "Acción desconocida");
    }
}
