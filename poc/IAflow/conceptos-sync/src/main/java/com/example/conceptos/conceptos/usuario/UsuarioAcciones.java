package com.example.conceptos.conceptos.usuario;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class UsuarioAcciones {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private final UsuarioRepositorio repositorio;

    public UsuarioAcciones(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * action registrar [user: U; name: string; email: string] => [user: U]
     */
    @Accion(nombre = "registrar", descripcion = "Registra nuevo usuario")
    public ResultadoAccion<Map<String, Object>> registrar(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String nombre = (String) entrada.get("nombre");
        String email = (String) entrada.get("email");

        // Validaciones
        if (nombre == null || nombre.isBlank()) {
            return ResultadoAccion.error("NAME_EMPTY", "El nombre es requerido");
        }

        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            return ResultadoAccion.error("EMAIL_INVALID", "Email inválido");
        }

        // Verificar unicidad (consulta al repositorio)
        if (repositorio.existePorNombre(nombre)) {
            return ResultadoAccion.error("NAME_EXISTS", "El nombre ya está en uso");
        }

        if (repositorio.existePorEmail(email)) {
            return ResultadoAccion.error("EMAIL_EXISTS", "El email ya está registrado");
        }

        // Guardar en base de datos
        repositorio.guardar(userId, nombre, email);

        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "nombre", nombre,
            "email", email
        ));
    }
}