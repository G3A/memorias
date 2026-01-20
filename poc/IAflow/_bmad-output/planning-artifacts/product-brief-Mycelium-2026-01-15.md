---
stepsCompleted: [1, 2, 3, 4, 5]
inputDocuments: ["D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\Implementación Mínima WYSIWID.md", "D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\Lo que ves es lo que hace_un patrón estructural para un software legible.md", "D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\2508.14511v2.pdf", "D:\\PruebasDeConcepto\\Mycelium\\docs\\project-context.md"]
date: 2026-01-15
author: Tavo
---

# Informe de Producto: Mycelium

## Resumen Ejecutivo

Mycelium busca transformar el ciclo de vida del desarrollo de software en la organización abordando problemas críticos como los errores en producción, la falta de estandarización, la alta deuda técnica, el código legado sin pruebas, los procesos de desarrollo lentos y el bajo retorno de inversión (RoI) de los productos. La solución propuesta es una plataforma unificada y un Centro de Excelencia (CoE) que facilitará la interacción entre los roles de la empresa, estandarizará los procesos, automatizará la generación de documentación y permitirá la gestión de la arquitectura y el código mediante DSLs en lenguaje natural y herramientas de low code, impulsando la eficiencia, la calidad y la rentabilidad.

---

## Visión Central

### Planteamiento del Problema

La organización enfrenta una serie de desafíos interconectados que impactan directamente la calidad, velocidad y rentabilidad del desarrollo de software. Estos incluyen la frecuente aparición de errores en producción, una alarmante falta de estandarización en los procesos y el código, una acumulación significativa de deuda técnica en sistemas legados sin cobertura de pruebas, la lentitud inherente de los procesos de desarrollo y, como resultado directo, productos que no están generando el retorno de inversión esperado.

### Impacto del Problema

Estos problemas se manifiestan agudamente en diversos frentes: el área de mesa de ayuda soporta el peso directo de las quejas de los usuarios, la desmotivación se extiende entre los colaboradores por la falta de aprendizaje y la carga de mantenimiento, el área de mercadeo experimenta una disminución en las ventas y un deterioro de la reputación de la empresa. Además, el equipo de infraestructura se encuentra constantemente en "modo bombero", realizando reinicios de servidores y despliegues de emergencia, mientras que el equipo de desarrollo, presionado por prioridades constantes, entrega soluciones que carecen de la robustez necesarias para una validación exhaustiva por parte de QA, lo que en última instancia conduce a la insatisfacción del cliente y a la posibilidad de renuncias, afectando negativamente la viabilidad de la empresa.

### Por Qué Fallan las Soluciones Actuales

Las soluciones actuales son fragmentadas, reactivas y no abordan la raíz de los problemas:
-   **Manejo de errores en producción:** Se basa en un proceso manual y lento a través de Mantis, que retrasa la resolución.
-   **Falta de estandarización y reutilización:** Prevalece la práctica de "copiar y pegar" en lugar de la reutilización, sin un catálogo de servicios visible, lo que fomenta la recreación de funcionalidades y la resistencia a la adopción de nuevas tecnologías.
-   **Deuda técnica:** Aunque Sonarqube ayuda en el análisis estático, no resuelve los problemas estructurales del código legado y la falta de pruebas.
-   **Procesos de desarrollo lentos:** La arquitectura monolítica con Java EE (EJBs) en Wildfly genera despliegues lentos, dificulta la escalabilidad horizontal y carece de trazabilidad y observabilidad efectivas, lo que resulta en una gran pérdida de tiempo en la depuración de logs manual. Además, el uso de Javax en lugar de Jakarta y la falta de pruebas unitarias y de aceptación son limitaciones críticas. La lógica de negocio en la base de datos dificulta el mantenimiento y refactorización.
-   **Bajo RoI:** Los altos costos de infraestructura asociados a la arquitectura actual contribuyen significativamente a la baja rentabilidad, y las restricciones de red dificultan el acceso a recursos externos.

### Solución Propuesta

Mycelium propone una plataforma unificada y un Centro de Excelencia (CoE) que transformará el desarrollo de software. Esta solución permitirá una interacción fluida y eficiente entre todos los roles de la empresa, utilizando lenguaje natural para orquestar los procesos de construcción de software. El CoE se encargará de:
1.  Asegurar la trazabilidad completa entre todos los procesos definidos.
2.  Gestionar la arquitectura y el código fuente mediante DSLs en lenguaje natural, inspirados en el patrón "Lo que ves es lo que hace", combinados con herramientas de low code para acelerar el desarrollo.
3.  Centralizar la gestión de tickets y PQRS para mesa de ayuda, IT y desarrollo.
4.  Estandarizar y automatizar la generación de documentos técnicos, de usuario y reglamentarios bajo normativas como ISO y CMMI nivel 3.
5.  Proveer integración y despliegue continuo desde la misma plataforma.
6.  Ofrecer un catálogo de conceptos reutilizables para que los Product Owners (PO) puedan construir propuestas de valor desde una base sólida.
7.  Implementar seguridad robusta a nivel de autenticación y autorización basada en roles.
8.  Integrar modelos y servicios de IA para apoyar diversas tareas dentro del CoE.
9.  Presentar métricas de cumplimiento y dashboards para la visualización gerencial y por área.
10. Generar indicadores de logro para evaluar la rentabilidad de las soluciones y guiar su optimización.

### Diferenciadores Clave

La solución Mycelium se distingue por su enfoque holístico y unificador. Su capacidad para consolidar y estandarizar todos los aspectos del ciclo de vida del software en un solo CoE, utilizando lenguaje natural y herramientas de low code, representa una ventaja competitiva significativa. La trazabilidad end-to-end, la automatización inteligente de la documentación, la reutilización de conceptos y la integración de IA no solo aliviarán la carga de trabajo de los colaboradores, sino que también impulsarán una cultura de eficiencia, innovación y rentabilidad, difícil de replicar para la competencia. La promesa de unificar el trabajo, eliminar distracciones y generar un alto RoI a través de una infraestructura optimizada es el núcleo de su valor único.

## Usuarios Objetivo

### Usuarios Primarios

**1. Desarrollador (Alex)**
*   **Rol y Contexto:** Desarrollador de software con 5 años de experiencia, trabajando en la mejora continua y adición de funcionalidades. Su día a día implica lidiar con código legado, deuda técnica y la presión de entregar valor rápidamente.
*   **Motivaciones y Objetivos:** Escribir código limpio, eficiente y mantenible; implementar nuevas funcionalidades de alto valor; reducir el tiempo dedicado a depuración y retrabajos; aprender y aplicar nuevas tecnologías de forma efectiva.
*   **Experiencia del Problema Actual:** Dedica tiempo excesivo a depurar errores en producción, enfrenta riesgos altos al modificar código heredado sin pruebas, sufre por la falta de estandarización que genera inconsistencias, pierde tiempo en procesos de despliegue lentos y en interpretar logs complejos.
*   **Visión de Éxito con Mycelium:** Poder enfocarse en desarrollar código innovador y de calidad, trabajando en un entorno estandarizado con DSLs y low-code que minimicen la deuda técnica. Beneficiarse de pruebas automatizadas y despliegues rápidos, con trazabilidad y documentación gestionadas automáticamente. Sentir que su tiempo se invierte en crear valor real.

**2. Arquitecto de Software (Sofia)**
*   **Rol y Contexto:** Arquitecta de Software Senior, responsable de definir la visión técnica, la arquitectura de sistemas, la escalabilidad y la mantenibilidad. Busca estandarización y cohesión entre los proyectos.
*   **Motivaciones y Objetivos:** Definir y aplicar arquitecturas sólidas y escalables; asegurar la coherencia técnica en toda la organización; reducir la complejidad sistémica; facilitar la adopción de tecnologías modernas y mejores prácticas.
*   **Experiencia del Problema Actual:** Dificultad para mantener la coherencia arquitectónica, modernizar sistemas legados con alta deuda técnica, diagnosticar problemas de rendimiento y seguridad a nivel de sistema debido a la falta de observabilidad, y la lenta adopción de innovaciones por parte de los equipos.
*   **Visión de Éxito con Mycelium:** Definir y aplicar arquitecturas de forma ágil y controlada a través del CoE y DSLs. Tener visibilidad completa de la arquitectura global para identificar patrones y reutilizar componentes. Innovar con confianza gracias a la integración de pruebas y despliegues continuos bajo estándares. Tomar decisiones arquitectónicas informadas con métricas y trazabilidad claras.

**3. Analista de Requisitos (Carlos)**
*   **Rol y Contexto:** Analista de Requisitos con 7 años de experiencia, enfocado en traducir necesidades de negocio en especificaciones técnicas claras y accionables. Colabora entre stakeholders y equipos técnicos.
*   **Motivaciones y Objetivos:** Capturar requisitos precisos y sin ambigüedades; asegurar la alineación entre negocio y desarrollo; garantizar que las soluciones entregadas aporten valor real; facilitar la comunicación y validación de requerimientos.
*   **Experiencia del Problema Actual:** Documentación manual y fragmentada de requisitos que genera ambigüedad, falta de trazabilidad entre requisitos, código y pruebas, dificultad para validar el cumplimiento de necesidades de negocio, lo que impacta el RoI y la satisfacción del usuario.
*   **Visión de Éxito con Mycelium:** Capturar requisitos de forma intuitiva y colaborativa (lenguaje natural). Tener trazabilidad automática de requisitos a código y documentación. Asegurar que cada requisito aporte al RoI esperado. Facilitar la comunicación y validación con todas las partes interesadas.

**4. Testers (Laura)**
*   **Rol y Contexto:** Analista de QA con 4 años de experiencia, centrada en asegurar la calidad mediante pruebas funcionales, de regresión y aceptación. Busca identificar y corregir errores antes de producción.
*   **Motivaciones y Objetivos:** Garantizar la calidad del software; identificar y reportar defectos de manera eficiente; optimizar el ciclo de pruebas; asegurar que el producto cumpla con los requisitos y expectativas del usuario.
*   **Experiencia del Problema Actual:** Dificultad para probar código legado sin pruebas de base, lo que hace su trabajo reactivo. Inconsistencias en el código que requieren adaptaciones constantes en los flujos de prueba. Dificultad para conectar un error en producción con su origen debido a la falta de trazabilidad. Pérdida de tiempo en interpretar logs complejos.
*   **Visión de Éxito con Mycelium:** Tener acceso a una plataforma donde las pruebas (unitarias, de aceptación) se integran desde el inicio del ciclo. Disfrutar de trazabilidad automática entre requisitos, código y casos de prueba. Poder enfocarse en pruebas de mayor valor (rendimiento, seguridad) al contar con automatización. Mayor claridad en la documentación para facilitar la comprensión de lo que se debe probar.

**5. Ingenieros de IT (David)**
*   **Rol y Contexto:** Ingeniero de IT responsable de infraestructura, despliegues, servidores y estabilidad general de los sistemas. Busca eficiencia operativa y minimización de incidentes.
*   **Motivaciones y Objetivos:** Mantener sistemas estables y disponibles; automatizar despliegues y operaciones; optimizar la infraestructura y reducir costos; asegurar la escalabilidad y seguridad de los sistemas.
*   **Experiencia del Problema Actual:** Constante "apagado de incendios" (reinicios de servidores, despliegues de emergencia); lidiar con infraestructura rígida y difícil de escalar (Wildfly); problemas de observabilidad y lentitud en la resolución de incidentes por logs complejos; altos costos de infraestructura.
*   **Visión de Éxito con Mycelium:** Unificar y automatizar despliegues, CI/CD y gestión de infraestructura. Facilitar la escalabilidad horizontal y reducir intervenciones manuales de emergencia. Contar con mejor observabilidad y métricas claras para optimizar recursos y reducir costos. Simplificar la gestión de seguridad y roles.

**6. Líder Técnico (Ricardo)**
*   **Rol y Contexto:** Supervisa la dirección técnica de proyectos específicos, guía a los desarrolladores, asegura la calidad del código y resuelve desafíos técnicos complejos.
*   **Motivaciones y Objetivos:** Entregar software escalable y mantenible de alta calidad; mentorizar al equipo de desarrollo de manera efectiva; asegurar la adherencia a estándares arquitectónicos; resolver bloqueos técnicos críticos rápidamente.
*   **Experiencia del Problema Actual:** Dificultad para mantener la consistencia en la calidad del código y la arquitectura debido a la falta de estandarización; dedica tiempo considerable a solucionar problemas complejos derivados de código legado y baja observabilidad; enfrenta desafíos para guiar efectivamente a los desarrolladores por la falta de procesos claros y componentes reutilizables.
*   **Visión de Éxito con Mycelium:** Contar con un proceso de desarrollo estandarizado y reforzado por Mycelium, resultando en calidad de código y coherencia arquitectónica consistentes. Aprovechar DSLs y low-code para prototipos y desarrollo más rápidos. Beneficiarse de mejor observabilidad y trazabilidad que reduzca el tiempo de diagnóstico. Mentorizar a los desarrolladores de manera más efectiva con pautas claras y patrones reutilizables del CoE.

**7. Líder de Proyecto (Elena)**
*   **Rol y Contexto:** Responsable de la planificación, ejecución y entrega general de proyectos, gestionando plazos, recursos y expectativas de los stakeholders.
*   **Motivaciones y Objetivos:** Entregar proyectos a tiempo y dentro del presupuesto; asegurar la satisfacción del stakeholder; gestionar riesgos eficazmente; mejorar la productividad y colaboración del equipo.
*   **Experiencia del Problema Actual:** Sufre retrasos debido a procesos de desarrollo lentos, retrabajos causados por requisitos poco claros o errores en producción, dificultad para rastrear el progreso y los riesgos del proyecto de forma precisa por falta de trazabilidad end-to-end, y desafíos en la gestión eficiente de recursos ante deuda técnica imprevista.
*   **Visión de Éxito con Mycelium:** Tener visibilidad completa del progreso del proyecto desde los requisitos hasta el despliegue, facilitada por las funcionalidades de trazabilidad de Mycelium. Entregar proyectos más rápido y con mayor calidad gracias a procesos estandarizados y reducción de retrabajos. Gestionar riesgos de forma proactiva con mejores insights y canales de comunicación más claros. Mejorar la colaboración del equipo y la asignación de recursos a través de la plataforma unificada del CoE.

**8. Coordinadora de Desarrollo (Maria)**
*   **Rol y Contexto:** Coordina las actividades de desarrollo, asigna tareas, gestiona flujos de trabajo y facilita la comunicación entre equipos de desarrollo, QA y otros departamentos.
*   **Motivaciones y Objetivos:** Facilitar un flujo de trabajo de desarrollo eficiente y sin cuellos de botella; asignar tareas de manera óptima; asegurar la alineación entre los diferentes roles del equipo; gestionar y priorizar incidencias y solicitudes.
*   **Experiencia del Problema Actual:** Dificultad para asignar tareas de manera efectiva debido a la falta de estandarización y la complejidad de los sistemas heredados; dedica mucho tiempo a coordinar manualmente entre desarrolladores, QA y mesa de ayuda para resolver incidencias; la falta de trazabilidad dificulta la priorización y el seguimiento de tickets.
*   **Visión de Éxito con Mycelium:** Gestionar flujos de trabajo de desarrollo fluidos y automatizados. Tener una visión clara de la carga de trabajo y el estado de las tareas de cada miembro del equipo. Utilizar el CoE para una gestión centralizada de tickets y PQRS, con trazabilidad automática. Reducir el tiempo dedicado a la coordinación manual y mejorar la eficiencia general del equipo de desarrollo.

### Usuarios Secundarios

**Usuario final de cada solución desarrollada por la empresa:**
*   **Rol y Contexto:** Personas que utilizan las aplicaciones desarrolladas por la empresa para sus tareas diarias o necesidades específicas. Su principal objetivo es realizar sus actividades de forma eficiente y sin interrupciones.
*   **Motivaciones y Objetivos:** Completar sus tareas de manera rápida, intuitiva y sin errores; obtener información precisa y útil; tener una experiencia de usuario fluida y satisfactoria.
*   **Experiencia del Problema Actual:** Sufren las consecuencias de los errores en producción, la lentitud de las aplicaciones y la falta de funcionalidades claras o intuitivas, lo que impacta negativamente su productividad y su percepción de la empresa.
*   **Visión de Éxito con Mycelium:** Experimentar aplicaciones estables, rápidas, intuitivas y que funcionen como se espera, sin errores ni tiempos de espera excesivos. Poder confiar en que las soluciones entregadas por la empresa son de alta calidad y están diseñadas pensando en sus necesidades.

## Métricas de Éxito

### Métricas de Éxito del Usuario

Para nuestros usuarios internos (los roles del equipo de desarrollo y operaciones) y externos (usuarios finales de las aplicaciones), el éxito se manifestará a través de los siguientes resultados y comportamientos:

*   **Mayor Productividad Individual y del Equipo:** Los colaboradores reportarán que dedican menos tiempo a tareas repetitivas o de bajo valor (depuración manual, interpretación de logs complejos, re-trabajo por falta de estandarización) y más tiempo a la creación de valor real e innovación.
*   **Reducción del Estrés Operacional:** Los ingenieros de IT y QA experimentarán una disminución en la frecuencia de "modos bombero" y en la necesidad de intervenciones manuales de emergencia, lo que se traducirá en entornos más estables y predecibles.
*   **Claridad y Predictibilidad en el Desarrollo:** Los desarrolladores y arquitectos se sentirán más seguros al implementar cambios, sabiendo que el código es legible, las pruebas son efectivas y la trazabilidad es automática. Los Project Leaders tendrán visibilidad completa del progreso.
*   **Mejora en la Calidad del Software:** Los usuarios finales experimentarán aplicaciones más estables, rápidas, intuitivas y que funcionen como se espera, sin errores ni tiempos de espera excesivos. Esto se reflejará en una mayor satisfacción.
*   **Empoderamiento y Habilitación:** Los roles no técnicos (Compositor, Analista de Requisitos) podrán contribuir directamente a la definición y orquestación de la lógica de negocio, sin depender de la codificación, lo que indica que Mycelium está democratizando el desarrollo.

### Objetivos de Negocio

1.  **Transformar la Deuda en Dividendo:** Nuestro objetivo no es solo "reducir el costo de mantenimiento en un 20%". Es **liberar a nuestros desarrolladores más talentosos de las cadenas del código legado para que puedan construir el futuro**. Queremos convertir el presupuesto que hoy se hunde en apagar incendios en un fondo de inversión para la innovación y la creación de nuevo valor. El éxito es cuando nuestros equipos dedican la mayor parte de su tiempo a crear, no a reparar.
2.  **Convertir la Velocidad en una Ventaja Estratégica:** No se trata de "acelerar la entrega en un 30%". Se trata de ser **los primeros en responder a las necesidades del mercado**. Queremos que nuestra capacidad para lanzar y adaptar funcionalidades sea tan rápida y fluida que se convierta en una ventaja competitiva decisiva. El éxito es cuando una idea de negocio se convierte en una solución en producción en semanas, no en trimestres.
3.  **Reconstruir la Confianza a través de la Calidad:** Más allá de "reducir los costos de soporte en un 15%", nuestro objetivo es **restaurar y elevar la reputación de nuestra marca**. Queremos que nuestros usuarios finales sientan que nuestras aplicaciones son fiables, estables y un placer de usar. El éxito se mide no solo en menos tickets de soporte, sino en clientes que se convierten en nuestros mayores promotores.
4.  **Hacer de nuestro Talento el Mayor Activo:** El objetivo no es solo "alcanzar un 25% más de eficiencia". Es **crear un entorno de trabajo donde el mejor talento quiera estar y quedarse**. Queremos que la frustración por herramientas obsoletas y procesos rotos sea reemplazada por la satisfacción de entregar trabajo de alta calidad. El éxito es un equipo de desarrollo motivado, empoderado y con una baja tasa de rotación.

### Indicadores Clave de Rendimiento (KPIs)

*   **Para "Transformar la Deuda en Dividendo":**
    *   **KPI 1:** Reducción del porcentaje de horas de desarrollo dedicadas a mantenimiento correctivo vs. nuevas funcionalidades (Objetivo: < 40% en 12 meses).
    *   **KPI 2:** Disminución del costo operativo de la infraestructura de sistemas legados (Objetivo: > 15% de ahorro en 12 meses).
*   **Para "Convertir la Velocidad en Ventaja":**
    *   **KPI 3:** Reducción del "Lead Time" promedio por funcionalidad (de idea a producción) a menos de 30 días.
    *   **KPI 4:** Incremento en la frecuencia de despliegues a producción (Objetivo: al menos un despliegue semanal por equipo).
*   **Para "Reconstruir la Confianza con Calidad":**
    *   **KPI 5:** Reducción del número de bugs críticos reportados por clientes en un 50% en 6 meses.
    *   **KPI 6:** Aumento del Net Promoter Score (NPS) o Índice de Satisfacción del Cliente (CSAT) en 10 puntos.
*   **Para "Hacer de nuestro Talento el Mayor Activo":**
    *   **KPI 7:** Aumento de la velocidad del equipo (story points por sprint) en un 25% sin aumentar las horas de trabajo.
    *   **KPI 8:** Mejora del "Employee Net Promoter Score" (eNPS) del equipo de tecnología.

## Alcance del MVP: "Demo de Alto Impacto"

El objetivo de este MVP es construir una demostración funcional y visualmente impactante del flujo de valor de Mycelium, enfocada en el escenario de "Notificación de Cambio de Estado de Orden" (Sección 6) y diseñada para una presentación a la gerencia.

### Funcionalidades Clave (En Alcance)

1.  **Entorno de Demostración Desplegable:**
    *   **Despliegue Directo en Microsoft App Service:** La aplicación Mycelium, incluyendo el Motor de Sincronización y los componentes necesarios, se configurará para desplegarse directamente en Azure App Service (sin contenedores), asegurando accesibilidad y facilidad de demostración.
    *   **Endpoint Público:** Un endpoint RESTful (ej. `POST /api/orden/{id}/enviada`) permitirá disparar el flujo de la regla de negocio, simulando un cambio de estado de orden.

2.  **Interfaz del Compositor para Negocio (Simplificada):**
    *   Una interfaz web simple y limpia donde un usuario no técnico (ej. un Product Owner) puede:
        *   Ver un catálogo de `Acciones` de negocio disponibles (ej. "Cuando una Orden cambie de estado", "Enviar un Email", "Registrar un Incidente").
        *   Construir la regla de negocio del ejemplo ("*Cuando una Orden se marque como 'Enviado', entonces enviar un Email*") de forma visual, quizás mediante menús desplegables o arrastrando bloques.

3.  **Catálogo de Conceptos y Orquestador de Sincronizaciones:**
    *   Los `Conceptos` necesarios para el escenario (Orden, Usuario, Notificación, Incidente) serán pre-definidos en archivos `.cpt` y cargados por el sistema.
    *   El **Orquestador Visual de Sincronizaciones** (para desarrolladores) permitirá construir o visualizar las reglas de sincronización (`.sync`) que interconectan estos `Conceptos`.
    *   El **Motor de Sincronización** ejecutará estas reglas, manejando éxitos y fallos, y generando un registro detallado de procedencia (con "flow tokens").

4.  **Dashboard de Métricas y Diagnóstico (Visual y en Vivo):**
    *   Una interfaz web que servirá como punto central para la demostración y el diagnóstico:
        *   **Widgets de Métricas (Visualización de Visión):** Mostrará indicadores de alto nivel (aunque con datos simulados o con contadores básicos) que reflejen los KPIs discutidos (ej. "Reglas Automatizadas: 1", "Tiempo de Implementación: 2 horas (vs. 2 semanas antes)", "Incidencias Resueltas: 1").
        *   **Feed de Eventos en Vivo:** Un panel que mostrará eventos clave en tiempo real, como la activación de la regla o el registro de un incidente.
        *   **Depurador Visual Integrado:** Al hacer clic en un evento o incidente, se visualizará el grafo de ejecución del flujo correspondiente, demostrando la capacidad de trazabilidad y diagnóstico inmediato.

### Fuera de Alcance para el MVP

*   **Asistencia por IA:** Todas las funcionalidades de IA para generación de código, optimización o sugerencias se postergan para fases futuras. El enfoque es el flujo manual.
*   **Funcionalidad Completa del Editor Visual de Pruebas (QA):** Aunque se podrá simular el escenario de prueba (ej. fallo de email) a través del Dashboard de Diagnóstico, no se desarrollará una interfaz completa para la creación de pruebas de QA.
*   **Gestión de Usuarios y Roles (RBAC):** La gestión de autenticación y autorización se simplificará al mínimo para la demo.
*   **Almacenamiento Persistente Avanzado:** Para el MVP, la persistencia de los estados de los Conceptos y los logs de procedencia será básica, quizás en memoria o en un almacenamiento local simple, no una base de datos distribuida o un sistema de eventos completo.
*   **Internacionalización/Localización:** La interfaz será en un único idioma.

### Criterios de Éxito del MVP

*   El MVP puede desplegarse exitosamente en Microsoft App Service.
*   La Interfaz del Compositor permite "activar" o configurar el escenario de "Notificación de Cambio de Estado de Orden".
*   El Motor de Sincronización ejecuta la regla y maneja el caso de éxito (email enviado) y el caso de fallo (email fallido -> incidente registrado).
*   El Dashboard de Métricas y Diagnóstico muestra la ejecución en vivo y permite depurar el flujo fallido.
*   La demostración a la gerencia impacta positivamente, comunicando el valor de Mycelium y su potencial.

### Visión Futura (Post-MVP)

Después de validar este MVP, la visión es expandir:
*   La Interfaz del Compositor para permitir la creación y edición visual completa de reglas por usuarios de negocio.
*   Integrar la asistencia de IA en cada rol para acelerar el desarrollo y la gestión.
*   Desarrollar un Catálogo de Conceptos completamente interactivo y gestionado.
*   Implementar pipelines CI/CD completos y automatización de cumplimiento normativo.