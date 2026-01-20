package com.example.conceptos.sincronizaciones;

import com.example.conceptos.nucleo.sincronizacion.*;
import com.example.conceptos.nucleo.dsl.Sincronizacion;
import com.example.conceptos.nucleo.dsl.tipos.*;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Sincronizaciones para el flujo de registro de usuario.
 *
 * 🤖 IA: Genera estas sincronizaciones desde prompts como:
 *        "Create syncs for user registration that validates password first"
 *
 * 👨‍💻 DEV: Revisa, prueba y ajusta según requisitos.
 *
 * ✅ PATRÓN VALIDAR ANTES DE CREAR:
 *
 * Flujo CORRECTO (implementado aquí):
 *   1. Web/request → Password/validar
 *   2. Password/validar[éxito] → Usuario/registrar
 *   3. Usuario/registrar[éxito] → Password/establecer
 *   4. Usuario/registrar[éxito] → Perfil/crear
 *   5. Perfil/crear[éxito] → Web/responder
 *
 * Flujo INCORRECTO (problema del paper):
 *   1. Web/request → Usuario/registrar  ❌ Crea usuario primero
 *   2. Usuario/registrar → Password/establecer ❌ Si falla, usuario ya existe
 */
@Component
public class RegistroSincronizaciones {

    private final MotorSincronizacion motor;

    public RegistroSincronizaciones(MotorSincronizacion motor) {
        this.motor = motor;
        registrarSincronizaciones();
    }

    private void registrarSincronizaciones() {

        // ═══════════════════════════════════════════════════════════════
        // SYNC 1: Al recibir request de registro → Validar password PRIMERO
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("ValidarPasswordRegistro")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindEntrada("password", "password")
                    .bindSalida("requestId", "requestId")
                    .requiereExito()
                    .y())
                .then(t -> t
                    .invocar("Password", "validar")
                    .argumento("password", Binding.de("password"))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 2: Si validación falla → Responder con error
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("ResponderPasswordInvalido")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindSalida("requestId", "requestId")
                    .requiereExito()
                    .y()
                    .patron("Password", "validar")
                    .requiereError()
                    .bindSalida("error", "error")
                    .bindSalida("mensaje", "mensaje")
                    .y())
                .then(t -> t
                    .invocar("Web", "responder")
                    .argumento("requestId", Binding.de("requestId"))
                    .argumentoFijo("codigo", 422)
                    .argumento("error", Binding.de("error"))
                    .argumento("mensaje", Binding.de("mensaje"))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 3: Si password válido → AHORA SÍ crear usuario
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("CrearUsuarioSiPasswordValido")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindEntrada("nombre", "nombre")
                    .bindEntrada("email", "email")
                    .bindEntrada("password", "password")
                    .bindSalida("requestId", "requestId")
                    .requiereExito()
                    .y()
                    .patron("Password", "validar")
                    .requiereExito()
                    .y())
                .where(w -> w
                    .bind(Funcion.UUID, "userId"))
                .then(t -> t
                    .invocar("Usuario", "registrar")
                    .argumento("userId", Binding.de("userId"))
                    .argumento("nombre", Binding.de("nombre"))
                    .argumento("email", Binding.de("email"))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 4: Si usuario creado → Establecer password
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("EstablecerPasswordDeUsuario")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindEntrada("password", "password")
                    .requiereExito()
                    .y()
                    .patron("Usuario", "registrar")
                    .bindSalida("userId", "userId")
                    .requiereExito()
                    .y())
                .then(t -> t
                    .invocar("Password", "establecer")
                    .argumento("userId", Binding.de("userId"))
                    .argumento("password", Binding.de("password"))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 5: Si usuario creado → Crear perfil por defecto
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("CrearPerfilPorDefecto")
                .when(w -> w
                    .patron("Usuario", "registrar")
                    .bindSalida("userId", "userId")
                    .requiereExito()
                    .y())
                .then(t -> t
                    .invocar("Perfil", "crear")
                    .argumento("userId", Binding.de("userId"))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 6: Si todo ok → Responder éxito
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("ResponderRegistroExitoso")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindSalida("requestId", "requestId")
                    .requiereExito()
                    .y()
                    .patron("Usuario", "registrar")
                    .bindSalida("userId", "userId")
                    .bindSalida("nombre", "nombre")
                    .bindSalida("email", "email")
                    .requiereExito()
                    .y()
                    .patron("Perfil", "crear")
                    .bindSalida("perfilId", "perfilId")
                    .requiereExito()
                    .y())
                .then(t -> t
                    .invocar("Web", "responder")
                    .argumento("requestId", Binding.de("requestId"))
                    .argumentoFijo("codigo", 201)
                    .argumentoObjeto("body", body -> body
                        .objeto("user", user -> user
                            .campo("id", Binding.de("userId"))
                            .campo("username", Binding.de("nombre"))
                            .campo("email", Binding.de("email"))))
                    .e())
                .build()
        );

        // ═══════════════════════════════════════════════════════════════
        // SYNC 7: Si usuario falla → Responder error (sin compensación!)
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(
            Sincronizacion.builder()
                .nombre("ResponderErrorUsuario")
                .when(w -> w
                    .patron("Web", "request")
                    .entradaFija("metodo", "registro")
                    .bindSalida("requestId", "requestId")
                    .requiereExito()
                    .y()
                    .patron("Usuario", "registrar")
                    .bindSalida("error", "error")
                    .bindSalida("mensaje", "mensaje")
                    .requiereError()
                    .y())
                .then(t -> t
                    .invocar("Web", "responder")
                    .argumento("requestId", Binding.de("requestId"))
                    .argumentoFijo("codigo", 422)
                    .argumento("error", Binding.de("error"))
                    .argumento("mensaje", Binding.de("mensaje"))
                    .e())
                .build()
        );
    }
}