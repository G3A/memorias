package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.conceptos.PasswordConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.conceptos.UserConcept;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor.SyncEngine;

import java.util.Map;

public class WYSIWIDExample {

    public static void main(String[] args) {
        // 1. Inicializar Motor y Conceptos
        SyncEngine engine = new SyncEngine();
        engine.registerConcept(new UserConcept());
        engine.registerConcept(new PasswordConcept());

        // 2. Definir Sincronizaciones (La lógica de negocio)
        
        /* 
           SYNC: SetPasswordOnRegister
           WHEN: User/register se completa exitosamente
           THEN: Invocar Password/set usando el ID generado y la password original
        */
        engine.registerSync(
            "SetPasswordOnRegister",
            // WHEN clause
            (event) -> event.input().concept().equals("User") 
                    && event.input().actionName().equals("register")
                    && event.output().isSuccess(),
            
            // THEN clause
            (event) -> {
                // Extraemos datos del evento anterior
                String newUserId = (String) event.output().data().get("userId");
                // Nota: En una app real, el password vendría del contexto de la petición original.
                // Aquí lo tomamos de los argumentos originales por simplicidad.
                String passwordRaw = (String) event.input().args().get("password");

                // Disparamos la siguiente acción
                engine.dispatch("Password", "set", Map.of(
                    "userId", newUserId,
                    "password", passwordRaw
                ));
            }
        );

        // SYNC: Bienvenida (Ejemplo de notificación)
        engine.registerSync(
            "SendWelcomeEmail",
            (event) -> event.input().concept().equals("User") 
                    && event.input().actionName().equals("register")
                    && event.output().isSuccess(),
            (event) -> {
                System.out.println("    📧 [Sistema de Correo] Enviando bienvenida a " + event.input().args().get("email"));
            }
        );

        // 3. Simular una petición externa (El "Web Request" del paper)
        System.out.println("--- Inicio del Flujo de Registro ---");
        
        Map<String, Object> requestPayload = Map.of(
            "username", "eagon_m",
            "email", "eagon@mit.edu",
            "password", "secret123" 
            // Nota: 'password' se pasa a User/register aunque User no lo use, 
            // para que esté disponible en el evento para la sincronización.
        );

        engine.dispatch("User", "register", requestPayload);
    }
}