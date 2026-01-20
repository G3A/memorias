package com.arbolconocimiento.nucleo.compartido;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;

public class Utilidades {

    public static void enviarFragmentoDatastar(SseEmitter emitter, String html) throws IOException {
        // La especificación SSE requiere que cada línea de datos empiece con "data: "
        // Spring SseEmitter.send() lo hace automáticamente, pero si pasamos un string
        // con saltos de línea, a veces puede dar problemas si no se usa el builder.
        
        // Lo más seguro es eliminar saltos de línea innecesarios o usar el builder correctamente.
        // Datastar también soporta el evento 'datastar-fragment'.
        
        // Opción A: Limpiar HTML (para SSE simple)
        String htmlLimpio = html.replaceAll("\\R", " "); 
        
        emitter.send(SseEmitter.event()
                .name("datastar-fragment")
                .data(htmlLimpio));
    }
}