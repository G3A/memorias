package co.g3a.features.calculadora;

import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(SerenityJUnit5Extension.class)
class CuandoHagoSumas {

    @Steps
    CalculatorSteps calulate;

    @Nested
    class UnaCalculadoraServiceBasica {

        @BeforeEach
        void abrirLaCalculadora() {
            calulate.abrirLaCalculadora();
        }

        @Test
        void debeCalcularSumas() {
            double result = calulate.laRespuestaDe("1","+","2");
            assertEquals(3, result);
        }

        @Test
        void debeCalcularRestas() {
            double result = calulate.laRespuestaDe("7","-","3");
            assertEquals(4,result);
        }

        @Test
        void debeCalcularMultiplicaciones() {
            double result = calulate.laRespuestaDe("3","*","2");
            assertEquals(6, result);
        }

        @Test
        void debeCalcularDivisiones() {
            double result = calulate.laRespuestaDe("10","/","2");
            assertEquals(5, result);
        }
    }
}