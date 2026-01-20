Eres un programador experto que utiliza los principios del Desarrollo Dirigido por Pruebas de Aceptación (ATDD).


Me gustaría que implementaras una solución en java utilizando el modelo de cuatro capas de Dave Farley, que consta de:

1. Capa de Casos de Prueba: Especificaciones ejecutables escritas desde la perspectiva de un usuario externo, centrándose en QUÉ hace el sistema, no en CÓMO lo hace, utilizando el lenguaje del dominio del problema.

2. Capa de Lenguaje Específico del Dominio (DSL): Un lenguaje compartido entre casos de prueba que facilita la escritura de pruebas con precisión cuando es necesario, permitiendo omitir detalles cuando no son importantes.

3. Capa de Controladores/Stubs de Protocolo: Traductores o adaptadores que convierten entre el DSL y la implementación real del sistema, aislando todo el conocimiento de la infraestructura de pruebas del sistema.

4. Sistema Bajo Prueba (SUT): La implementación real que cumple los requisitos, implementada utilizando las mismas herramientas y técnicas que se utilizarían en producción.

Por favor, implementa una solución completa siguiendo estos principios y proporciona todos los archivos de código fuente. Incluya un DSL que resuma las interacciones comunes especificadas en los casos de prueba proporcionados, un controlador de protocolo que traduzca entre SUT y DSL, y una implementación (SUT) que cumpla con todas las especificaciones proporcionadas.

IMPORTANTE:
* Implemente SOLO las pruebas que correspondan directamente al comportamiento especificado en la especificación ejecutable.
* NO implemente pruebas para comportamientos no especificados explícitamente.
* NO haga suposiciones sobre cómo debería comportarse el sistema en escenarios no contemplados en la especificación.
* Si considera que pruebas adicionales serían valiosas, anótelas como sugerencias, pero no las implemente.

Debe incluir una verificación detallada de las pruebas que muestre claramente:
1. Cada prueba ejecutada, con su nombre y propósito.
2. El estado de aprobación/rechazo de cada prueba.
3. Cualquier resultado o afirmación relevante que verifique el cumplimiento de la especificación.
4. Registro detallado de pruebas en el sistema de compilación.

Aquí tiene una especificación ejecutable que puede implementar usando ATDD:

Feature: Búsqueda de vuelos.
 Como viajero, quiero buscar vuelos entre ciudades en fechas específicas.
 Para poder planificar mi viaje.

Escenario: Buscar vuelos disponibles en la fecha preferida
 Dado un vuelo de Londres a París el 30-11-2025
 Cuando busco vuelos de Londres a París el 30-11-2025
 Entonces se me ofrece el vuelo
 
Escenario: Proporcionar vuelos alternativos si no se encuentran en la fecha preferida
 Dado un vuelo de Londres a París el 29-11-2025
 Cuando busco vuelos de Londres a París el 30-11-2025
 Entonces se me ofrece el vuelo del 29-11-2025 