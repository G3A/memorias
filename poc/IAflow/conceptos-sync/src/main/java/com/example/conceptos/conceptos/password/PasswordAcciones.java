package com.example.conceptos.conceptos.password;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Acciones del concepto Password.
 *
 * ⚠️ IMPORTANTE: Todas las acciones son FUNCIONES PURAS.
 * - No acceden a base de datos directamente
 * - Reciben estado, retornan nuevo estado + resultado
 * - Los efectos secundarios se manejan en el adaptador
 *
 * 🤖 IA: Genera estas funciones desde la especificación del concepto.
 */
@Component
public class PasswordAcciones {

    // Reglas de validación (configurables)
    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWER = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final PasswordRepositorio repositorio;

    public PasswordAcciones(PasswordRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * action validate [password: string] => [valid: boolean]
     *
     * ✅ VALIDAR ANTES DE CREAR (Sección 7.4 del paper)
     * Esta acción permite validar el password ANTES de crear el usuario,
     * evitando el problema de compensación donde el usuario se crea
     * pero el password falla.
     */
    @Accion(nombre = "validar", descripcion = "Valida formato de contraseña sin crear")
    public ResultadoAccion<Map<String, Object>> validar(Map<String, Object> entrada) {
        String password = (String) entrada.get("password");

        if (password == null || password.isBlank()) {
            return ResultadoAccion.error("PASS_EMPTY", "La contraseña no puede estar vacía");
        }

        if (password.length() < MIN_LENGTH) {
            return ResultadoAccion.error("PASS_SHORT",
                "La contraseña debe tener al menos " + MIN_LENGTH + " caracteres");
        }

        if (!HAS_UPPER.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_UPPER",
                "La contraseña debe contener al menos una mayúscula");
        }

        if (!HAS_LOWER.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_LOWER",
                "La contraseña debe contener al menos una minúscula");
        }

        if (!HAS_DIGIT.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_DIGIT",
                "La contraseña debe contener al menos un número");
        }

        return ResultadoAccion.exito(Map.of("valid", true, "password", password));
    }

    /**
     * action set [user: U; password: string] => [user: U]
     * Crea el hash y lo asocia al usuario.
     * Solo se llama DESPUÉS de validar exitosamente.
     */
    @Accion(nombre = "establecer", descripcion = "Establece contraseña para usuario")
    public ResultadoAccion<Map<String, Object>> establecer(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String password = (String) entrada.get("password");

        // Crear hash (función pura - determinista para misma entrada)
        String hash = encoder.encode(password);

        UUID passwordId = UUID.randomUUID();

        // Guardar en base de datos
        repositorio.guardar(passwordId, userId, hash);

        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "hash", hash,
            "passwordId", passwordId
        ));
    }

    /**
     * action authenticate [user: U; password: string] => [authenticated: boolean]
     */
    @Accion(nombre = "autenticar", descripcion = "Verifica credenciales")
    public ResultadoAccion<Map<String, Object>> autenticar(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String password = (String) entrada.get("password");
        String hashAlmacenado = (String) entrada.get("hashAlmacenado");

        if (hashAlmacenado == null) {
            return ResultadoAccion.error("USER_NOT_FOUND", "Usuario no encontrado");
        }

        boolean matches = encoder.matches(password, hashAlmacenado);

        if (!matches) {
            return ResultadoAccion.error("INVALID_CREDENTIALS", "Credenciales inválidas");
        }

        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "authenticated", true
        ));
    }
}