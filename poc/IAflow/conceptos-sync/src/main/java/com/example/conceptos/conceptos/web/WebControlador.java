package com.example.conceptos.conceptos.web;

import com.example.conceptos.nucleo.sincronizacion.MotorSincronizacion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Controlador REST para el concepto Web.
 */
@RestController
@RequestMapping("/api")
public class WebControlador {

    private final MotorSincronizacion motor;

    public WebControlador(MotorSincronizacion motor) {
        this.motor = motor;
    }

    @PostMapping("/users")
    public ResponseEntity<?> registrarUsuario(@RequestBody Map<String, Object> request) {
        // Iniciar flujo con Web/request
        var registro = motor.iniciarFlujo("Web", "request",
            Map.of(
                "metodo", "registro",
                "requestId", UUID.randomUUID(),
                "nombre", request.get("username"),
                "email", request.get("email"),
                "password", request.get("password")
            ));

        // Buscar respuesta en el flujo
        var registros = motor.obtenerRegistrosPorFlujo(registro.flujoId());
        var respuesta = registros.stream()
            .filter(r -> "Web".equals(r.concepto()) && "responder".equals(r.accion()))
            .findFirst();

        if (respuesta.isPresent()) {
            var salida = respuesta.get().salida();
            Integer codigo = (Integer) salida.get("codigo");
            if (codigo == 201) {
                return ResponseEntity.status(201).body(salida.get("body"));
            } else {
                return ResponseEntity.status(codigo != null ? codigo : 500)
                    .body(Map.of("error", salida.get("error"), "message", salida.get("mensaje")));
            }
        }

        return ResponseEntity.status(500).body(Map.of("error", "No response generated"));
    }
}