package co.g3a.features.calculadora;

/**
 * Calculadora genérica con API encadenable.
 * Soporta cualquier tipo numérico: Integer, Double, Float, Long, etc.
 * Internamente usa double para los cálculos.
 *
 * Ejemplo de uso:
 * new Calculadora<Integer>().setValue(2).add(3).getResult(); // 5.0
 */
public class CalculadoraService<T extends Number> {
    private double result;
    private boolean hasError;
    private String errorMessage;

    public CalculadoraService() {
        this.result = 0.0;
        this.hasError = false;
        this.errorMessage = "";
    }

    public CalculadoraService<T> setValue(T value) {
        if (value == null) {
            setError("Valor inicial no puede ser nulo");
            return this;
        }
        this.result = value.doubleValue();
        this.hasError = false;
        this.errorMessage = "";
        return this;
    }

    public CalculadoraService<T> add(T x) {
        if (!hasError && x != null) {
            double temp = this.result + x.doubleValue();
            if (Double.isInfinite(temp)) {
                setError("Overflow: resultado fuera de rango");
            } else {
                this.result = temp;
            }
        }
        return this;
    }

    public CalculadoraService<T> subtract(T x) {
        if (!hasError && x != null) {
            double temp = this.result - x.doubleValue();
            if (Double.isInfinite(temp)) {
                setError("Overflow: resultado fuera de rango");
            } else {
                this.result = temp;
            }
        }
        return this;
    }

    public CalculadoraService<T> multiply(T x) {
        if (!hasError && x != null) {
            double temp = this.result * x.doubleValue();
            if (Double.isInfinite(temp)) {
                setError("Overflow: resultado fuera de rango");
            } else {
                this.result = temp;
            }
        }
        return this;
    }

    public CalculadoraService<T> divide(T x) {
        if (!hasError && x != null) {
            if (x.doubleValue() == 0.0) {
                setError("División por cero no permitida");
            } else {
                double temp = this.result / x.doubleValue();
                if (Double.isInfinite(temp)) {
                    setError("Overflow: resultado fuera de rango");
                } else {
                    this.result = temp;
                }
            }
        }
        return this;
    }

    public CalculadoraService<T> power(T x) {
        if (!hasError && x != null) {
            double exp = x.doubleValue();
            if (this.result == 0.0 && exp < 0.0) {
                setError("0 elevado a potencia negativa es indefinido");
            } else {
                double temp = Math.pow(this.result, exp);
                if (Double.isInfinite(temp) || Double.isNaN(temp)) {
                    setError("Resultado fuera de rango o indefinido");
                } else {
                    this.result = temp;
                }
            }
        }
        return this;
    }

    public CalculadoraService<T> sqrt() {
        if (!hasError) {
            if (this.result < 0.0) {
                setError("Raíz cuadrada de número negativo no permitida");
            } else {
                this.result = Math.sqrt(this.result);
            }
        }
        return this;
    }

    public CalculadoraService<T> reset() {
        this.result = 0.0;
        this.hasError = false;
        this.errorMessage = "";
        return this;
    }

    public double getResult() {
        if (hasError) {
            throw new IllegalStateException(errorMessage);
        }
        return result;
    }

    public boolean hasError() {
        return hasError;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    private void setError(String message) {
        this.hasError = true;
        this.errorMessage = message;
    }
}