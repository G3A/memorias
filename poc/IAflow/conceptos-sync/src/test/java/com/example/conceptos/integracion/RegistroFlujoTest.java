package com.example.conceptos.integracion;

import com.example.conceptos.nucleo.sincronizacion.MotorSincronizacion;
import com.example.conceptos.nucleo.sincronizacion.RegistroAccion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = com.example.conceptos.aplicacion.ConceptosApplication.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class RegistroFlujoTest {

    @Autowired
    private MotorSincronizacion motor;

    @Test
    void registroExitoso() {
        // Given
        Map<String, Object> request = Map.of(
            "username", "testuser",
            "email", "test@example.com",
            "password", "ValidPass123"
        );

        // When
        RegistroAccion inicio = motor.iniciarFlujo("Web", "request",
            Map.of(
                "metodo", "registro",
                "requestId", UUID.randomUUID(),
                "nombre", request.get("username"),
                "email", request.get("email"),
                "password", request.get("password")
            ));

        // Then
        var registros = motor.obtenerRegistrosPorFlujo(inicio.flujoId());

        // Verificar que se ejecutaron las acciones esperadas
        assertThat(registros)
            .extracting(RegistroAccion::concepto)
            .contains("Web", "Password", "Usuario", "Perfil");

        assertThat(registros)
            .extracting(RegistroAccion::accion)
            .contains("request", "validar", "registrar", "establecer", "crear", "responder");

        // Verificar respuesta exitosa
        var respuesta = registros.stream()
            .filter(r -> "Web".equals(r.concepto()) && "responder".equals(r.accion()))
            .findFirst();

        assertThat(respuesta).isPresent();
        assertThat(respuesta.get().salida().get("codigo")).isEqualTo(201);
    }

    @Test
    void registroConPasswordInvalido() {
        // Given
        Map<String, Object> request = Map.of(
            "username", "testuser",
            "email", "test@example.com",
            "password", "weak"
        );

        // When
        RegistroAccion inicio = motor.iniciarFlujo("Web", "request",
            Map.of(
                "metodo", "registro",
                "requestId", UUID.randomUUID(),
                "nombre", request.get("username"),
                "email", request.get("email"),
                "password", request.get("password")
            ));

        // Then
        var registros = motor.obtenerRegistrosPorFlujo(inicio.flujoId());

        // Verificar validación falló
        var validacion = registros.stream()
            .filter(r -> "Password".equals(r.concepto()) && "validar".equals(r.accion()))
            .findFirst();

        assertThat(validacion).isPresent();
        assertThat(validacion.get().esExito()).isFalse();

        // Verificar respuesta de error
        var respuesta = registros.stream()
            .filter(r -> "Web".equals(r.concepto()) && "responder".equals(r.accion()))
            .findFirst();

        assertThat(respuesta).isPresent();
        assertThat(respuesta.get().salida().get("codigo")).isEqualTo(422);
    }
}