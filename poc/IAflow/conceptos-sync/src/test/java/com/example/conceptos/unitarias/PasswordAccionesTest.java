package com.example.conceptos.unitarias;

import com.example.conceptos.conceptos.password.PasswordAcciones;
import com.example.conceptos.nucleo.concepto.ResultadoAccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordAccionesTest {

    private PasswordAcciones acciones;

    @BeforeEach
    void setUp() {
        // Para testing unitario, podríamos usar un mock del repositorio
        // Por simplicidad, usamos la implementación real con in-memory
        acciones = new PasswordAcciones(null); // null porque no guardamos en unit tests
    }

    @Test
    void validarPasswordValida() {
        Map<String, Object> entrada = Map.of("password", "ValidPass123");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Exito.class);
        var exito = (ResultadoAccion.Exito<Map<String, Object>>) resultado;
        assertThat(exito.valor().get().get("valid")).isEqualTo(true);
    }

    @Test
    void validarPasswordMuyCorta() {
        Map<String, Object> entrada = Map.of("password", "short");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("PASS_SHORT");
    }

    @Test
    void validarPasswordSinMayuscula() {
        Map<String, Object> entrada = Map.of("password", "lowercase123");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("PASS_NO_UPPER");
    }

    @Test
    void validarPasswordSinMinuscula() {
        Map<String, Object> entrada = Map.of("password", "UPPERCASE123");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("PASS_NO_LOWER");
    }

    @Test
    void validarPasswordSinDigito() {
        Map<String, Object> entrada = Map.of("password", "NoDigitsHere");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("PASS_NO_DIGIT");
    }

    @Test
    void validarPasswordVacia() {
        Map<String, Object> entrada = Map.of("password", "");

        var resultado = acciones.validar(entrada);

        assertThat(resultado).isInstanceOf(ResultadoAccion.Error.class);
        var error = (ResultadoAccion.Error<Map<String, Object>>) resultado;
        assertThat(error.codigo()).isEqualTo("PASS_EMPTY");
    }
}