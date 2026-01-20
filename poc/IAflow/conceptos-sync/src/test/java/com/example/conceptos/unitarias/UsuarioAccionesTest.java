package com.example.conceptos.unitarias;

import com.example.conceptos.conceptos.usuario.Usuario;
import com.example.conceptos.conceptos.usuario.UsuarioAcciones;
import com.example.conceptos.conceptos.usuario.UsuarioRepositorio;
import com.example.conceptos.nucleo.concepto.ResultadoAccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioAccionesTest {

    private UsuarioAcciones acciones;
    private TestUsuarioRepositorio repositorio;

    @BeforeEach
    void setUp() {
        repositorio = new TestUsuarioRepositorio();
        acciones = new UsuarioAcciones(repositorio);
    }

    @Test
    void registrarUsuarioValido() {
        Map<String, Object> entrada = Map.of(
            "userId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "test@example.com"
        );

        var resultado = acciones.registrar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Exito.class);
        var exito = (ResultadoAccion.Exito<Map<String, Object>>) resultado;
        assertThat(exito.valor().get().get("nombre")).isEqualTo("testuser");
        assertThat(exito.valor().get().get("email")).isEqualTo("test@example.com");
    }

    @Test
    void registrarUsuarioConNombreVacio() {
        Map<String, Object> entrada = Map.of(
            "userId", UUID.randomUUID(),
            "nombre", "",
            "email", "test@example.com"
        );

        var resultado = acciones.registrar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("NAME_EMPTY");
    }

    @Test
    void registrarUsuarioConEmailInvalido() {
        Map<String, Object> entrada = Map.of(
            "userId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "invalid-email"
        );

        var resultado = acciones.registrar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("EMAIL_INVALID");
    }

    @Test
    void registrarUsuarioConNombreDuplicado() {
        // Primero registrar uno
        var userId1 = UUID.randomUUID();
        Map<String, Object> entrada1 = Map.of(
            "userId", userId1,
            "nombre", "testuser",
            "email", "test1@example.com"
        );
        acciones.registrar(entrada1);

        // Intentar registrar otro con mismo nombre
        var userId2 = UUID.randomUUID();
        Map<String, Object> entrada2 = Map.of(
            "userId", userId2,
            "nombre", "testuser",
            "email", "test2@example.com"
        );

        var resultado = acciones.registrar(entrada2);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("NAME_EXISTS");
    }

    @Test
    void registrarUsuarioConEmailDuplicado() {
        // Primero registrar uno
        var userId1 = UUID.randomUUID();
        Map<String, Object> entrada1 = Map.of(
            "userId", userId1,
            "nombre", "user1",
            "email", "test@example.com"
        );
        acciones.registrar(entrada1);

        // Intentar registrar otro con mismo email
        var userId2 = UUID.randomUUID();
        Map<String, Object> entrada2 = Map.of(
            "userId", userId2,
            "nombre", "user2",
            "email", "test@example.com"
        );

        var resultado = acciones.registrar(entrada2);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("EMAIL_EXISTS");
    }

    // Implementación in-memory para testing
    private static class TestUsuarioRepositorio implements UsuarioRepositorio {

        private record UsuarioRecord(UUID id, String nombre, String email) {}

        private final Map<String, UsuarioRecord> usuariosPorNombre = new HashMap<>();
        private final Map<String, UsuarioRecord> usuariosPorEmail = new HashMap<>();
        private final Map<UUID, UsuarioRecord> usuariosPorId = new HashMap<>();

        @Override
        public void guardar(UUID userId, String nombre, String email) {
            var record = new UsuarioRecord(userId, nombre, email);
            usuariosPorNombre.put(nombre, record);
            usuariosPorEmail.put(email, record);
            usuariosPorId.put(userId, record);
        }

        @Override
        public Optional<Usuario> buscarPorId(UUID userId) {
            return Optional.ofNullable(usuariosPorId.get(userId))
                .map(r -> new Usuario(r.id, r.nombre, r.email));
        }

        @Override
        public Optional<Usuario> buscarPorEmail(String email) {
            return Optional.ofNullable(usuariosPorEmail.get(email))
                .map(r -> new Usuario(r.id, r.nombre, r.email));
        }

        @Override
        public boolean existePorNombre(String nombre) {
            return usuariosPorNombre.containsKey(nombre);
        }

        @Override
        public boolean existePorEmail(String email) {
            return usuariosPorEmail.containsKey(email);
        }

        @Override
        public boolean existePorNombreExcluyendo(String nombre, UUID userId) {
            var existing = usuariosPorNombre.get(nombre);
            return existing != null && !existing.id.equals(userId);
        }

        @Override
        public boolean existePorEmailExcluyendo(String email, UUID userId) {
            var existing = usuariosPorEmail.get(email);
            return existing != null && !existing.id.equals(userId);
        }
    }
}