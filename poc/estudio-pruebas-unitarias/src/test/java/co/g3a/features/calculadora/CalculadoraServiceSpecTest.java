package co.g3a.features.calculadora;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
@DisplayName("Calculadora")
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class CalculadoraServiceSpecTest {

    @Nested
    //@DisplayName("Dada una calculadora básica")
    class Dada_una_calculadora_básica {
        CalculadoraService calculadoraService;

        @BeforeEach
        void dado() {
            calculadoraService = new CalculadoraService();
        }

        @Test
        void entonces_el_valor_inicial_debe_ser_cero() {
            assertEquals(0.0, calculadoraService.getResult());
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación suma")
        class Cuando_utilizo_la_operación_suma {

            @ParameterizedTest(name = "Sumar {0} y {1} debe resultar en {2}")
            @CsvSource({
                    "2, 4, 6",
                    "0, 0, 0",
                    "-1, 1, 0",
                    "5, -3, 2",
                    "10, 15, 25",
                    "0.5, 0.5, 1.0",
                    "-10.5, 5.5, -5.0"
            })
            void entonces_la_suma_debe_ser_correcta(double a, double b, double expected) {
                calculadoraService.add(a).add(b);
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces debe manejar overflow correctamente")
            void entonces_debe_manejar_overflow_correctamente() {
                calculadoraService.setValue(Double.MAX_VALUE).add(Double.MAX_VALUE);
                assertTrue(calculadoraService.hasError());
                assertEquals("Overflow: resultado fuera de rango", calculadoraService.getErrorMessage());
            }
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación resta")
        class Cuando_utilizo_la_operación_resta {

            @ParameterizedTest(name = "Restar {1} de {0} debe resultar en {2}")
            @CsvSource({
                    "10, 5, 5",
                    "0, 0, 0",
                    "5, 10, -5",
                    "-5, -3, -2",
                    "10.5, 0.5, 10.0",
                    "100, 200, -100"
            })
            void entonces_la_resta_debe_ser_correcta(double a, double b, double expected) {
                calculadoraService.setValue(a).subtract(b);
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación multiplicación")
        class Cuando_utilizo_la_operación_multiplicación {

            @ParameterizedTest(name = "Multiplicar {0} por {1} debe resultar en {2}")
            @CsvSource({
                    "2, 3, 6",
                    "0, 100, 0",
                    "-2, 3, -6",
                    "-2, -3, 6",
                    "0.5, 2, 1",
                    "10, 0.1, 1"
            })
            void entonces_la_multiplicación_debe_ser_correcta(double a, double b, double expected) {
                calculadoraService.setValue(a).multiply(b);
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces multiplicar por cero debe dar cero")
            void entonces_multiplicar_por_cero_debe_dar_cero() {
                calculadoraService.setValue(100).multiply(0);
                assertEquals(0, calculadoraService.getResult());
            }
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación división")
        class Cuando_utilizo_la_operación_división {

            @ParameterizedTest(name = "Dividir {0} entre {1} debe resultar en {2}")
            @CsvSource({
                    "10, 2, 5",
                    "15, 3, 5",
                    "-10, 2, -5",
                    "10, -2, -5",
                    "1, 2, 0.5",
                    "0, 5, 0"
            })
            void entonces_la_división_debe_ser_correcta(double a, double b, double expected) {
                calculadoraService.setValue(a).divide(b);
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces dividir por cero debe generar error")
            void entonces_dividir_por_cero_debe_generar_error() {
                calculadoraService.setValue(10).divide(0);
                assertTrue(calculadoraService.hasError());
                assertEquals("División por cero no permitida", calculadoraService.getErrorMessage());
                assertThrows(IllegalStateException.class, () -> calculadoraService.getResult());
            }
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación potencia")
        class Cuando_utilizo_la_operación_potencia {

            @ParameterizedTest(name = "{0} elevado a {1} debe resultar en {2}")
            @CsvSource({
                    "2, 3, 8",
                    "5, 2, 25",
                    "10, 0, 1",
                    "2, -1, 0.5",
                    "4, 0.5, 2",
                    "1, 100, 1"
            })
            void entonces_la_potencia_debe_ser_correcta(double base, double exponente, double expected) {
                calculadoraService.setValue(base).power(exponente);
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces cero elevado a potencia negativa debe generar error")
            void entonces_cero_elevado_a_negativo_debe_generar_error() {
                calculadoraService.setValue(0).power(-2);
                assertTrue(calculadoraService.hasError());
                assertEquals("0 elevado a potencia negativa es indefinido", calculadoraService.getErrorMessage());
            }
        }

        @Nested
        //@DisplayName("Cuando utilizo la operación raíz cuadrada")
        class Cuando_utilizo_la_operación_raíz_cuadrada {

            @ParameterizedTest(name = "Raíz cuadrada de {0} debe resultar en {1}")
            @CsvSource({
                    "4, 2",
                    "9, 3",
                    "16, 4",
                    "0, 0",
                    "1, 1",
                    "0.25, 0.5"
            })
            void entonces_la_raíz_cuadrada_debe_ser_correcta(double numero, double expected) {
                calculadoraService.setValue(numero).sqrt();
                assertEquals(expected, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces raíz cuadrada de número negativo debe generar error")
            void entonces_raíz_de_negativo_debe_generar_error() {
                calculadoraService.setValue(-4).sqrt();
                assertTrue(calculadoraService.hasError());
                assertEquals("Raíz cuadrada de número negativo no permitida", calculadoraService.getErrorMessage());
            }
        }

        @Nested
        //@DisplayName("Cuando encadeno múltiples operaciones")
        class Cuando_encadeno_operaciones {

            @Test
            //@DisplayName("Entonces debe calcular correctamente operaciones complejas")
            void entonces_debe_calcular_operaciones_complejas() {
                // (5 + 3) * 2 - 4 / 2 = 8 * 2 - 2 = 16 - 2 = 14
                calculadoraService.setValue(5)
                        .add(3)
                        .multiply(2)
                        .subtract(4);
                assertEquals(12, calculadoraService.getResult(), 0.001);
            }

            @Test
            //@DisplayName("Entonces debe detener el cálculo al encontrar un error")
            void entonces_debe_detener_al_encontrar_error() {
                calculadoraService.setValue(10)
                        .divide(0)  // Error aquí
                        .add(5)     // Esta operación no debe ejecutarse
                        .multiply(2);

                assertTrue(calculadoraService.hasError());
                assertEquals("División por cero no permitida", calculadoraService.getErrorMessage());
            }
        }

        @Nested
        //@DisplayName("Cuando reseteo la calculadora")
        class Cuando_reseteo_la_calculadora {

            @Test
            //@DisplayName("Entonces debe volver al estado inicial")
            void entonces_debe_volver_al_estado_inicial() {
                calculadoraService.setValue(100).add(50);
                assertEquals(150, calculadoraService.getResult());

                calculadoraService.reset();
                assertEquals(0, calculadoraService.getResult());
                assertFalse(calculadoraService.hasError());
            }

            @Test
            //@DisplayName("Entonces debe limpiar errores previos")
            void entonces_debe_limpiar_errores() {
                calculadoraService.divide(0);
                assertTrue(calculadoraService.hasError());

                calculadoraService.reset();
                assertFalse(calculadoraService.hasError());
                assertEquals(0, calculadoraService.getResult());
            }
        }
    }
}