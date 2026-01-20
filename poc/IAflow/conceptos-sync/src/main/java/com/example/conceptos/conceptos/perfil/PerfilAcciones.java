package com.example.conceptos.conceptos.perfil;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class PerfilAcciones {

    @Accion(nombre = "crear", descripcion = "Crea perfil por defecto para usuario")
    public ResultadoAccion<Map<String, Object>> crear(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        UUID perfilId = UUID.randomUUID();

        return ResultadoAccion.exito(Map.of(
            "perfilId", perfilId,
            "userId", userId,
            "bio", "",      // Bio vacía por defecto
            "imagen", ""    // Imagen vacía por defecto
        ));
    }
}