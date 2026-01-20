# 📘 Manual de Desarrollo BDD para Calculadora

## 🎯 Objetivo
Este manual describe el proceso completo de desarrollo dirigido por comportamiento (BDD) para implementar una calculadora con operaciones matemáticas básicas.

## 📋 Índice
1. [Fase 1: Definición de Comportamiento](#fase-1)
2. [Fase 2: Especificación en Gherkin](#fase-2)
3. [Fase 3: Diseño Técnico](#fase-3)
4. [Fase 4: Implementación de Pruebas](#fase-4)
5. [Fase 5: Implementación del Código](#fase-5)
6. [Fase 6: Refactorización](#fase-6)

---

## 📝 Fase 1: Definición de Comportamiento {#fase-1}

### Paso 1.1: Identificar Stakeholders
- **Usuario final**: Persona que usará la calculadora
- **Product Owner**: Define requisitos funcionales
- **Equipo de desarrollo**: Implementa la solución

### Paso 1.2: Definir User Stories
```
Como [usuario]
Quiero [funcionalidad]
Para [beneficio/objetivo]
```

**Ejemplo:**
```
Como usuario de la aplicación
Quiero poder realizar operaciones matemáticas básicas
Para resolver cálculos numéricos de forma eficiente
```

### Paso 1.3: Criterios de Aceptación
Para cada historia, definir:
- ✅ Comportamiento esperado en casos normales
- ⚠️ Casos límite
- ❌ Casos de error

**Ejemplo para División:**
- ✅ Dividir 10 entre 2 = 5
- ⚠️ Dividir 0 entre 5 = 0
- ❌ Dividir por 0 = Error

---

## 🥒 Fase 2: Especificación en Gherkin {#fase-2}

### Paso 2.1: Estructura del Feature
```gherkin
# language: es
Característica: [Nombre descriptivo]
  Como [rol]
  Quiero [funcionalidad]
  Para [beneficio]
```

### Paso 2.2: Escribir Escenarios
Usar el patrón Given-When-Then:

```gherkin
Escenario: [Descripción del escenario]
  Dado [contexto inicial]
  Cuando [acción]
  Entonces [resultado esperado]
```

### Paso 2.3: Usar Esquemas para Datos
```gherkin
Esquema del escenario: [Descripción]
  Dado que tengo una calculadora
  Cuando <acción> con <parámetros>
  Entonces el resultado debe ser <resultado>
  
  Ejemplos:
    | parámetros | resultado |
    | ...        | ...       |
```

### Paso 2.4: Validación con Stakeholders
- Revisar escenarios con Product Owner
- Confirmar que cubren todos los casos de uso
- Ajustar según feedback

---

## 🏗️ Fase 3: Diseño Técnico {#fase-3}

### Paso 3.1: Definir API Pública
```java
public interface ICalculadora {
    Calculadora add(double x);
    Calculadora subtract(double x);
    Calculadora multiply(double x);
    Calculadora divide(double x);
    double getResult();
    void reset();
}
```

### Paso 3.2: Diseñar Manejo de Errores
```java
// Estrategia 1: Excepciones
throw new ArithmeticException("División por cero");

// Estrategia 2: Estado de error (elegida)
private boolean hasError;
private String errorMessage;
```

### Paso 3.3: Patrones de Diseño
- **Fluent Interface**: Para encadenar operaciones
- **Builder Pattern**: Para construcción compleja
- **State Pattern**: Para manejo de estados

### Paso 3.4: Diagrama de Clases
```
┌─────────────────┐
│   Calculadora   │
├─────────────────┤
│ - result: double│
│ - hasError: bool│
│ - errorMsg: String│
├─────────────────┤
│ + add()         │
│ + subtract()    │
│ + multiply()    │
│ + divide()      │
│ + getResult()   │
│ + reset()       │
└─────────────────┘
```

---

## 🧪 Fase 4: Implementación de Pruebas {#fase-4}

### Paso 4.1: Estructura de Pruebas BDD
```java
@DisplayName("Calculadora")
class CalculadoraSpecTest {
    @Nested
    @DisplayName("Dada una calculadora")
    class Given {
        @Nested
        @DisplayName("Cuando realizo operación")
        class When {
            @Test
            @DisplayName("Entonces obtengo resultado")
            void then() {
                // Implementación
            }
        }
    }
}
```

### Paso 4.2: Escribir Pruebas (TDD - Red)
1. **Escribir prueba que falle**
```java
@Test
void entonces_suma_debe_ser_correcta() {
    calculadora.add(2).add(3);
    assertEquals(5, calculadora.getResult());
}
```

### Paso 4.3: Categorizar Pruebas
- **Happy Path**: Casos normales ✅
- **Edge Cases**: Casos límite ⚠️
- **Error Cases**: Casos de error ❌

### Paso 4.4: Pruebas Parametrizadas
```java
@ParameterizedTest
@CsvSource({
    "2, 3, 5",
    "0, 0, 0",
    "-1, 1, 0"
})
void testSuma(double a, double b, double expected) {
    // Implementación
}
```

---

## 💻 Fase 5: Implementación del Código {#fase-5}

### Paso 5.1: Implementación Mínima (TDD - Green)
```java
public class Calculadora {
    private double result = 0;
    
    public Calculadora add(double x) {
        this.result += x;
        return this;
    }
    
    public double getResult() {
        return result;
    }
}
```

### Paso 5.2: Ejecutar Pruebas
```bash
mvn test
# o
gradle test
```

### Paso 5.3: Implementar Incrementalmente
1. ✅ Hacer pasar una prueba
2. ✅ Verificar que no rompe otras
3. ✅ Commit
4. 🔄 Repetir

### Paso 5.4: Manejo de Errores
```java
public Calculadora divide(double x) {
    if (x == 0) {
        setError("División por cero no permitida");
    } else {
        this.result /= x;
    }
    return this;
}
```

---

## ♻️ Fase 6: Refactorización {#fase-6}

### Paso 6.1: Code Smells a Buscar
- 📏 Métodos muy largos
- 🔄 Código duplicado
- 🎯 Responsabilidades múltiples
- 📛 Nombres poco descriptivos

### Paso 6.2: Aplicar Principios SOLID
- **S**ingle Responsibility
- **O**pen/Closed
- **L**iskov Substitution
- **I**nterface Segregation
- **D**ependency Inversion

### Paso 6.3: Mejorar Legibilidad
```java
// Antes
if (x == 0) { 
    hasError = true; 
    errorMessage = "err"; 
}

// Después
if (isDivisionByZero(x)) {
    setError("División por cero no permitida");
}

private boolean isDivisionByZero(double divisor) {
    return divisor == 0;
}
```

### Paso 6.4: Documentación
```java
/**
 * Divide el resultado actual por el valor especificado.
 * 
 * @param divisor el valor por el cual dividir
 * @return this para encadenamiento de métodos
 * @throws IllegalStateException si el divisor es cero
 */
public Calculadora divide(double divisor) {
    // Implementación
}
```

---

## 📊 Métricas de Calidad

### Cobertura de Código
- Objetivo: > 80% de cobertura
- Herramientas: JaCoCo, Cobertura

### Complejidad Ciclomática
- Objetivo: < 10 por método
- Herramientas: SonarQube, PMD

### Deuda Técnica
- Monitorear y reducir progresivamente
- Usar SonarQube para tracking

---

## ✅ Checklist Final

- [ ] Todos los escenarios Gherkin están cubiertos
- [ ] Pruebas pasan en verde
- [ ] Cobertura > 80%
- [ ] Sin code smells críticos
- [ ] Documentación actualizada
- [ ] Code review aprobado
- [ ] CI/CD configurado y funcionando

---

## 📚 Recursos Adicionales

- [Cucumber Documentation](https://cucumber.io/docs)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Clean Code - Robert C. Martin](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882)
- [BDD in Action](https://www.manning.com/books/bdd-in-action)

---

## 🎓 Conclusión

El proceso BDD asegura que:
1. El software cumple con las expectativas del negocio
2. El código es mantenible y testeable
3. La documentación está siempre actualizada
4. Los errores se detectan temprano
5. El equipo tiene un lenguaje común

Siguiendo este proceso paso a paso, garantizamos la calidad y mantenibilidad del software desarrollado.