package com.arbolconocimiento.funcionalidades.nodos;

import com.arbolconocimiento.funcionalidades.nodos.dto.SolicitudCrearNodo;
import com.arbolconocimiento.nucleo.compartido.Utilidades;
import com.arbolconocimiento.nucleo.i18n.Localizador;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;

@RestController
@Validated
public class ControladorNodos {

    private final ServicioNodos servicioNodos;
    private final TemplateEngine templateEngine;
    private final Localizador localizador;

    public ControladorNodos(ServicioNodos servicioNodos, TemplateEngine templateEngine, Localizador localizador) {
        this.servicioNodos = servicioNodos;
        this.templateEngine = templateEngine;
        this.localizador = localizador;
    }

    // REST: Crear nodo
    @PostMapping(path = "/api/nodos", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> crearNodo(@RequestBody @Validated SolicitudCrearNodo solicitud) {
        servicioNodos.crearNodo(solicitud.contenido(), solicitud.padreId());
        return ResponseEntity.ok().build();
    }

    // REST: Eliminar nodo
    @DeleteMapping("/api/nodos/{id}")
    public ResponseEntity<Void> eliminarNodo(@PathVariable UUID id) {
        servicioNodos.eliminarNodo(id);
        return ResponseEntity.ok().build();
    }

    // SSE: Renderizar lista de nodos raíz (Imperativo con Virtual Threads)
    @GetMapping("/sse/nodos/raiz")
    public SseEmitter sseNodosRaiz() {
        // Timeout 0 = infinito (gestionado por Datastar)
        SseEmitter emitter = new SseEmitter(0L);
        
        // Ejecutamos en un Virtual Thread para no bloquear el pool principal
        Executors.newVirtualThreadPerTaskExecutor().submit(() -> {
            try {
                List<Nodo> nodos = servicioNodos.obtenerHijos(null);

                for (Nodo nodo : nodos) {
                    String html = renderizarTarjetaNodo(nodo);
                    // Limpieza básica de saltos de línea para evitar romper el stream SSE
                    // (jte genera HTML formateado con saltos de línea que pueden confundir al parser SSE si no se manejan bien)
                    Utilidades.enviarFragmentoDatastar(emitter, html);
                }
                
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    // SSE: Renderizar modal crear nodo
    @GetMapping("/sse/nodos/modal/crear")
    public SseEmitter sseModalCrearNodo(@RequestParam(required = false) UUID padreId) {
        SseEmitter emitter = new SseEmitter(0L);

        Executors.newVirtualThreadPerTaskExecutor().submit(() -> {
            try {
                StringOutput salida = new StringOutput();
                templateEngine.render(
                        "funcionalidades/nodos/modal_crear.jte",
                        Map.of("i18n", localizador, "padreId", padreId != null ? padreId : ""),
                        salida
                );

                emitter.send(SseEmitter.event()
                        .name("datastar-fragment")
                        .data(salida.toString()));
                
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String renderizarTarjetaNodo(Nodo nodo) {
        StringOutput salida = new StringOutput();
        templateEngine.render(
                "funcionalidades/nodos/tarjeta_nodo.jte",
                Map.of("nodo", nodo, "i18n", localizador),
                salida
        );
        return salida.toString();
    }
}