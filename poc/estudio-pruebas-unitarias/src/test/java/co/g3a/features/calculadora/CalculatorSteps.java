package co.g3a.features.calculadora;

import net.serenitybdd.annotations.Step;

public class CalculatorSteps {

    CalculadoraService<Integer> calculadoraService;

    @Step("Abre la calculadora")
    public void abrirLaCalculadora(){
        calculadoraService = new CalculadoraService<Integer>();
    }

    @Step("Calcula la respuesta de {0} {1} {2}")
    public double laRespuestaDe(String a, String operator, String b) {
        // Interact with the the calculator to perform the calculation

        switch (operator){
            case "+": return calculadoraService.setValue(Integer.parseInt(a)).add(Integer.parseInt(b)).getResult() ;
            case "-": return calculadoraService.setValue(Integer.parseInt(a)).subtract(Integer.parseInt(b)).getResult() ;
            case "*": return calculadoraService.setValue(Integer.parseInt(a)).multiply(Integer.parseInt(b)).getResult() ;
            case "/": return calculadoraService.setValue(Integer.parseInt(a)).divide(Integer.parseInt(b)).getResult() ;
            default: return 0;
        }
    }
}