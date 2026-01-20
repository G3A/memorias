# language: es
Característica: Calculadora con operaciones básicas
  Como usuario de la aplicación
  Quiero poder realizar operaciones matemáticas básicas
  Para resolver cálculos numéricos de forma encadenada

  Antecedentes:
    Dado que tengo una calculadora nueva

  Escenario: Valor inicial de la calculadora
    Entonces el resultado debe ser 0

  Esquema del escenario: Realizar sumas
    Cuando establezco el valor en <valor_inicial>
    Y sumo <sumando>
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | valor_inicial | sumando | resultado |
      | 5            | 3       | 8         |
      | 0            | 0       | 0         |
      | -5           | 5       | 0         |
      | 10.5         | 0.5     | 11        |

  Esquema del escenario: Realizar restas
    Cuando establezco el valor en <valor_inicial>
    Y resto <sustraendo>
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | valor_inicial | sustraendo | resultado |
      | 10           | 5          | 5         |
      | 0            | 5          | -5        |
      | -5           | -5         | 0         |

  Esquema del escenario: Realizar multiplicaciones
    Cuando establezco el valor en <valor_inicial>
    Y multiplico por <multiplicador>
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | valor_inicial | multiplicador | resultado |
      | 5            | 3             | 15        |
      | 10           | 0             | 0         |
      | -2           | -3            | 6         |
      | 0.5          | 2             | 1         |

  Esquema del escenario: Realizar divisiones válidas
    Cuando establezco el valor en <valor_inicial>
    Y divido entre <divisor>
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | valor_inicial | divisor | resultado |
      | 10           | 2       | 5         |
      | 15           | 3       | 5         |
      | -10          | 2       | -5        |
      | 0            | 5       | 0         |

  Escenario: División por cero
    Cuando establezco el valor en 10
    Y divido entre 0
    Entonces debe producirse un error con mensaje "División por cero no permitida"

  Esquema del escenario: Calcular potencias
    Cuando establezco el valor en <base>
    Y elevo a la potencia <exponente>
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | base | exponente | resultado |
      | 2    | 3         | 8         |
      | 5    | 2         | 25        |
      | 10   | 0         | 1         |
      | 4    | 0.5       | 2         |

  Escenario: Potencia inválida - cero elevado a negativo
    Cuando establezco el valor en 0
    Y elevo a la potencia -2
    Entonces debe producirse un error con mensaje "0 elevado a potencia negativa es indefinido"

  Esquema del escenario: Calcular raíces cuadradas
    Cuando establezco el valor en <numero>
    Y calculo la raíz cuadrada
    Entonces el resultado debe ser <resultado>

    Ejemplos:
      | numero | resultado |
      | 4      | 2         |
      | 9      | 3         |
      | 16     | 4         |
      | 0      | 0         |

  Escenario: Raíz cuadrada de número negativo
    Cuando establezco el valor en -4
    Y calculo la raíz cuadrada
    Entonces debe producirse un error con mensaje "Raíz cuadrada de número negativo no permitida"

  Escenario: Operaciones encadenadas
    Cuando establezco el valor en 5
    Y sumo 3
    Y multiplico por 2
    Y resto 4
    Entonces el resultado debe ser 12

  Escenario: Error detiene operaciones encadenadas
    Cuando establezco el valor en 10
    Y divido entre 0
    Y sumo 5
    Y multiplico por 2
    Entonces debe producirse un error con mensaje "División por cero no permitida"

  Escenario: Reset después de operaciones
    Cuando establezco el valor en 100
    Y sumo 50
    Y reseteo la calculadora
    Entonces el resultado debe ser 0

  Escenario: Reset después de error
    Cuando establezco el valor en 10
    Y divido entre 0
    Y reseteo la calculadora
    Entonces el resultado debe ser 0
    Y no debe haber errores