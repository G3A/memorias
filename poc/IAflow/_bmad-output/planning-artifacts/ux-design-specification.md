---
stepsCompleted: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
inputDocuments:
  - "D:\\PruebasDeConcepto\\Mycelium\\_bmad-output\\planning-artifacts\\product-brief-Mycelium-2026-01-15.md"
  - "D:\\PruebasDeConcepto\\Mycelium\\docs\\project-context.md"
  - "D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\Lo que ves es lo que hace_un patrón estructural para un software legible.md"
  - "D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\Implementación Mínima WYSIWID.md"
  - "D:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\2508.14511v2.pdf"
  - "d:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\2508.14511v2.md"
  - "d:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\diseño-de-interfaces.md"
  - "d:\\PruebasDeConcepto\\Mycelium\\docs\\información-de-investigación\\índice-contenido-iaflow.md"
---

# UX Design Specification Mycelium

**Author:** Tavo
**Date:** 2026-01-15

---

<!-- UX design content will be appended sequentially through collaborative workflow steps -->

## Executive Summary

### Project Vision

Mycelium busca crear una plataforma unificada y un Centro de Excelencia (CoE) para transformar el ciclo de vida del desarrollo de software. Esto abordará problemas como errores en producción, falta de estandarización, deuda técnica, procesos lentos y bajo retorno de inversión. La solución propuesta utilizará DSLs en lenguaje natural y herramientas de bajo código para gestionar la arquitectura y el código, automatizar la documentación y estandarizar los procesos, mejorando la eficiencia, la calidad y la rentabilidad, y apoyando un proceso Scrum bien ejecutado.

### Target Users

Los usuarios principales son roles diversos dentro de una empresa de desarrollo de software: Desarrolladores, Arquitectos de Software, Analistas de Requisitos, Product Owners, Diseñadores UX, Testers, Ingenieros de IT, Líderes Técnicos, Líderes de Proyecto y Coordinadores de Desarrollo. El UX debe adaptarse a diferentes niveles de habilidad técnica y roles, buscando empoderar a cada usuario para que se enfoque en tareas de alto valor, reduzca el trabajo repetitivo y mejore la colaboración. Los usuarios finales de las soluciones desarrolladas por la empresa también son usuarios secundarios clave, esperando aplicaciones estables, rápidas e intuitivas.

### Key Design Challenges

*   **Interfaz Unificada y Flexible:** ¿Cómo crear una única interfaz cohesiva que satisfaga las diversas necesidades y habilidades técnicas de desarrolladores, arquitectos, analistas de negocio, Product Owners, diseñadores UX y gerentes sin abrumar a ninguno de ellos?
*   **Visualización de la Complejidad:** ¿Cómo visualizar eficazmente información compleja como todo el ciclo de vida de desarrollo de software (SDLC), el estado del proyecto, las dependencias y el ROI de una manera que sea completa para los usuarios técnicos y fácil de digerir para los interesados del negocio?
*   **Integración Fluida con Scrum:** ¿Cómo diseñar la plataforma para que apoye y guíe de forma natural un proceso Scrum "bien hecho", integrándose sin problemas en todas las ceremonias (planificación, reuniones diarias, revisiones, retrospectivas) y en el trabajo asíncrono?

### Design Opportunities

*   **Paneles de Control Basados en Roles:** Crear paneles de control personalizables y adaptados a las necesidades específicas de cada rol de usuario, incluyendo Product Owners, Analistas de Requisitos y Diseñadores UX (por ejemplo, un desarrollador ve sus tareas y métricas de código, un PO ve el progreso hacia los objetivos de negocio y el ROI, un Analista de Requisitos ve el estado de los requisitos, y un un Diseñador UX ve maquetas y flujos de usuario).
*   **Flujos de Trabajo "Guiados":** Diseñar flujos de trabajo que guíen activamente a los usuarios a través de los procesos estandarizados (por ejemplo, crear una historia de usuario, ejecutar una prueba, desplegar una funcionalidad), reduciendo la carga cognitiva y reforzando las mejores prácticas.
*   **Lienzo Colaborativo:** Crear un espacio visual compartido donde los diferentes roles puedan colaborar en tiempo real, por ejemplo, durante el refinamiento del backlog o la planificación del sprint, cerrando la brecha entre los equipos técnicos y de negocio.

## Core User Experience

### Defining Experience

The core of the Mycelium experience is the proactive search and reuse of organizational assets—be it software components, documentation, or historical solutions. The platform is designed to make this process of discovery and application as efficient and seamless as possible for all user roles. The single most critical action is the flawless implementation of these reusable components, complete with verifiable unit and acceptance tests.

### Platform Strategy

Mycelium will be a web application, primarily interacted with via mouse and keyboard. The backend will be built with Spring Boot 4 and Java 21, with Maven for dependency management. The frontend will utilize the JTE templating engine and Data-Star for minimal UI-level code, concentrating logic in the backend. Source code will be managed in Git on Azure Repos across multiple repositories. The application must support offline functionality and will integrate with REST services using JWT or other authentication schemes.

### Effortless Interactions

The user experience will be guided at every step from role-based dashboards. Key interactions are designed to be effortless:
*   **Proactive Search:** A powerful, keyword-based search with keyboard shortcuts to instantly find reusable assets.
*   **Instant Access:** Key functions like user profile, breadcrumbs, ticket creation, and the entire flow from ticket-to-requirement-to-tests-to-code will be immediately accessible.
*   **Intent-Driven Actions:** Users will leverage predefined DSLs that clearly denote their intent, allowing the system to handle the execution.
*   **Continuous Assistance:** The platform will provide constant assistance to prevent users from feeling overwhelmed.
*   **Simplified Workflows:** Inspired by established CoE patterns (like Camunda's), the platform will eliminate unnecessary steps found in competing products, focusing on a streamlined process.

### Critical Success Moments

The success of the user experience is defined by these key moments:
*   **Realization of Value ("This is better"):** Users realize the platform's superiority when they receive accurate results, streamline their work in a predictable and focused manner, and feel the system practically and easily amplifying their daily efforts.
*   **Feeling of Accomplishment:** Users feel successful when the input they request from the platform is precisely what they need to produce an expected output.
*   **Make-or-Break Interaction:** The entire experience hinges on the seamless search and application of reusable assets. Failure in this core loop would be a critical failure for the whole platform. The detailed workflows for Enablement, Tooling, Delivery, Communication, and Governance are the make-or-break flows that must be flawlessly executed.
*   **First-Time Success:** A new user first experiences success when they can easily navigate through a relevant workflow and complete it satisfactorily from start to finish.

### Experience Principles

The following principles will guide all UX decisions:
1.  **Claridad Guiada (Guided Clarity):** The interface must actively guide users through complex workflows, making every step feel natural and predictable.
2.  **Reutilización sin Fricción (Frictionless Reusability):** The most important user journey is find-and-reusing existing assets. This process, from search to implementation, must be seamless, fast, and effortless.
3.  **Intención sobre Ejecución (Intention over Execution):** The platform should understand the user's *intent* (e.g., via DSLs) and automate the underlying execution, abstracting away unnecessary complexity.
4.  **Valor Tangible y Visible (Visible, Tangible Value):** Users must always see how their actions connect to the larger project goals and the overall business value (ROI).

## Desired Emotional Response

### Primary Emotional Goals

The primary emotional goal for Mycelium users is to feel a sense of **profound satisfaction and empowerment**. They should feel that the platform is an intelligent partner that actively helps them in their role-specific tasks. The secondary goals are to instill feelings of **tranquility and security**, knowing their work is standardized and high-quality, leading to **happiness** and **autonomy with sense**.

### Emotional Journey Mapping

The emotional journey is designed to be positive and reinforcing at every stage:
*   **First Discovery:** Users should feel **intrigued, hopeful, empowered, and confident** as they realize the platform's potential to solve their current frustrations.
*   **Core Experience:** During tasks, the feeling should be one of **productivity, flow, control, security, and effective collaboration**.
*   **Task Completion:** Upon completion, users should feel **satisfied, accomplished, relieved, and proud** of the high-quality, valuable work they've produced.
*   **Error Handling:** If something goes wrong, the platform will foster **confidence in recovery, curiosity for learning, and a sense of security** by providing clear, understandable guidance.
*   **Returning:** Return usage should be driven by **confidence, positive anticipation, and a feeling that the tool is an indispensable** part of their professional workflow.

### Micro-Emotions

The most critical micro-emotions to cultivate are:
*   **Confidence and Trust:** Users must trust the platform and feel confident in their actions.
*   **Excitement:** Generated through quick wins and tangible progress.
*   **Accomplishment:** Fostered by clear visualization of progress and celebration of completed tasks.
*   **Delight:** Achieved by going beyond mere functionality to offer unexpected help and pleasant interactions.
*   **Belonging:** Created by fostering a visible culture of contribution and community around reusable assets.

The platform will actively combat **confusion, frustration, anxiety, isolation, and skepticism**.

### Design Implications

To achieve these emotional goals, the design will incorporate:
*   **Confidence & Trust:** Clear, consistent feedback and guided workflows that enforce best practices.
*   **Excitement:** Features that provide "quick wins," such as one-click generation of complex component skeletons from reusable assets.
*   **Accomplishment:** Role-based dashboards that visualize progress and celebrate the completion of tasks and sprints.
*   **Delight:** Proactive assistance that not only solves problems but also suggests improvements and shortcuts, complemented by thoughtful micro-interactions.
*   **Belonging:** An internal marketplace for reusable assets that includes community recognition features like usage counters.

### Emotional Design Principles

The following principles will guide our emotional design decisions:
1.  **Design for Empowerment:** Every feature should make the user feel more capable and in control.
2.  **Cultivate Confidence:** Build trust through reliability, clarity, and predictable outcomes.
3.  **Embed Satisfaction:** Ensure that completing a task is not just a neutral event, but a rewarding experience.
4.  **Foster Community:** Design features that encourage and visualize collaborative success.

## UX Pattern Analysis & Inspiration

### Inspiring Products Analysis

*   **Notion / Airtable:** These products excel at providing **flexibilidad** for organizing information and customizing views (dashboards, Kanban) through modular content blocks. Their success lies in empowering users with a "blank canvas" that adapts and grows with their needs, fostering a sense of ownership.
*   **Figma / Miro:** These are masters of **real-time visual collaboration**. Their use of multiplayer cursors and instant updates creates a lively and engaging sense of teamwork, making them a benchmark for Mycelium's "Collaborative Canvas".
*   **Linear / Jira (Modern Approach):** Linear is renowned for its **speed and efficiency** in developer task management, achieved through keyboard-centric navigation and streamlined workflows. This focus on eliminating friction is a core inspiration for Mycelium's productivity goals.

### Transferable UX Patterns

*   **Navigation Patterns:**
    *   **Customizable Views/Dashboards (from Notion/Airtable):** Essential for providing role-specific, focused information.
    *   **Keyboard-First Navigation & Command Palette (from Linear):** To empower power users with speed and efficiency.
*   **Interaction Patterns:**
    *   **Modular Content Blocks (from Notion):** For building dynamic and reusable documentation and dashboard widgets.
    *   **Real-time Collaborative Canvas (from Figma/Miro):** For joint planning sessions, brainstorming, and visual design.
    *   **Optimized & Automated Task Workflows (from Linear):** To automate status changes and transitions for development tasks.
*   **Visual Patterns:**
    *   **Clean, Minimalist Design (from Notion/Linear):** To keep the focus on content and reduce cognitive load.
    *   **Consistent Iconography & Intuitive Toolbars (from Figma):** To ensure ease of use and quick discoverability of features.

### Anti-Patterns to Avoid

*   **Over-complexity and Feature Bloat:** Avoid a cluttered interface with too many options.
*   **Fragmented Experiences:** Ensure the platform feels unified, not like a collection of disconnected tools.
*   **Lack of Real-time Feedback:** All user actions must have immediate and clear responses.
*   **Steep, Unguided Learning Curves:** The platform must be intuitive and provide guidance, especially for a user base with mixed skill levels.

### Design Inspiration Strategy

*   **Adopt:**
    *   **Modular Content Blocks (Notion):** For flexible dashboards and documentation.
    *   **Real-time Collaborative Canvas (Figma/Miro):** For joint planning and visual design.
    *   **Keyboard-First & Command Palette (Linear):** For power-user productivity.
*   **Adapt:**
    *   **Linked Information Systems (Notion/Airtable):** To create robust traceability between all SDLC assets.
    *   **Automated Workflow Triggers (Linear):** Tailored to Mycelium's specific SDLC processes (e.g., auto-generating tests from requirements).
*   **Avoid:**
    *   **Excessive, unguided configuration complexity.**
    *   **Generic, impersonal dashboards.**
    *   **Slow or unresponsive interactions.**

## Fundamento del Sistema de Diseño

### Elección del Sistema de Diseño

Basado en las necesidades del proyecto y el deseo de una interfaz de usuario moderna, pulida y probada, hemos seleccionado **Material Design 3**, que se implementará a través de **Material Web Components (MWC)**.

### Justificación de la Selección

*   **Estética y Usabilidad:** MWC proporciona la estética pulida y bien considerada del Material Design de Google, lo que se alinea perfectamente con el objetivo de crear una aplicación moderna y de alta calidad. Incluye las mejores prácticas de usabilidad y accesibilidad ya incorporadas.
*   **Compatibilidad Técnica:** Como biblioteca de Web Components estándar, MWC es independiente del framework. Esto la convierte en una opción ideal para nuestra arquitectura técnica, ya que se puede utilizar sin problemas con el motor de plantillas del lado del servidor JTE, sin forzar la adopción de un pesado framework de JavaScript del lado del cliente.
*   **Velocidad de Desarrollo:** Aprovechar un sistema completo y establecido como Material Design acelerará significativamente el desarrollo, permitiendo que el equipo se concentre en la lógica de negocio y los flujos de trabajo complejos en lugar de construir componentes básicos de UI desde cero.

### Enfoque de Implementación

Nuestro enfoque será integrar la biblioteca de Material Web Components en el proceso de construcción del frontend. Todos los nuevos elementos de la interfaz de usuario se construirán utilizando los componentes MWC apropiados por defecto. Esto asegura la consistencia en toda la plataforma desde el primer día.

### Estrategia de Personalización

Aunque nos adheriremos a los principios básicos de Material Design, lo personalizaremos para crear una identidad única para Mycelium. La estrategia de personalización se centrará en:
*   **Tematización (Theming):** Definir una paleta de colores personalizada (primario, secundario, de acento) y una escala tipográfica que se alinee con la marca Mycelium.
*   **Estilización de Componentes:** Usar las propiedades personalizadas de CSS (custom properties) expuestas por MWC para ajustar el estilo de componentes específicos (ej. radio de borde, densidad) para que se ajusten a nuestra apariencia deseada.
*   **Componentes Personalizados:** Cuando un patrón de UI requerido no esté disponible en la biblioteca de MWC, desarrollaremos nuestros propios componentes personalizados, asegurando que se construyan siguiendo los mismos estándares de calidad y accesibilidad.

### **PARTE 1: VISIÓN GENERAL Y ARQUITECTURA**

#### **1.1. Introducción a Concept Studio (Mycelium)**

El nombre **Mycelium** se inspira en el mundo natural. El micelio es la red subterránea de filamentos, invisible en la superficie, que conecta un ecosistema entero, como un bosque. De manera análoga, esta plataforma crea una **red de orquestación de lógica de negocio** que conecta de forma invisible pero fundamental todos los componentes de software (los "Conceptos"), permitiéndoles colaborar y reaccionar como un organismo unificado. El nombre captura la esencia de un sistema interconectado, resiliente y que opera en un nivel fundamental.



**Concept Studio**, el núcleo de Mycelium, es una plataforma de **orquestación visual** diseñada para construir y gestionar la lógica de negocio de aplicaciones complejas. Su propósito es separar la *intención* de la *implementación*, permitiendo que la lógica de cómo interactúan las diferentes partes de un sistema se defina de manera visual y declarativa, sin estar acoplada directamente al código que la ejecuta.

El principio fundamental es **"Lo que ves es lo que hace" (WYSIWID)**. En Mycelium, esto significa que los diagramas de flujo y las configuraciones que un usuario crea en la interfaz son una representación fiel y directa de cómo se orquestarán en tiempo de ejecución un conjunto de **componentes de negocio (Conceptos) pre-construidos en Java**. La plataforma no genera la lógica interna de estos componentes, sino que genera la "configuración" (el DSL) que el motor del sistema utilizará para conectarlos.

Esto permite que diferentes roles colaboren de manera efectiva: los **Arquitectos y Desarrolladores** construyen componentes de negocio robustos y reutilizables, mientras que los **Desarrolladores de Lógica** o **Analistas Técnicos** usan la interfaz visual de Mycelium para "cablear" estos componentes y crear flujos de negocio complejos.

#### **1.2. Arquitectura de Alto Nivel**

La arquitectura de Mycelium se basa en el desacoplamiento total entre la lógica de negocio (el "qué hacer") y la orquestación (el "cuándo y en qué orden hacerlo").

1.  **Conceptos (Componentes Java Pre-construidos):** Son el corazón de la implementación. Se trata de clases Java (`@Service` en Spring, por ejemplo) escritas manualmente por desarrolladores. Cada clase representa un dominio de negocio (ej. `GestionUsuarios.java`, `ProcesadorPagos.java`) y expone su funcionalidad a través de métodos públicos bien definidos, que son las "Acciones". Estos componentes contienen la lógica de negocio real y son completamente independientes entre sí.

2.  **Motor de Sincronización (Runtime Engine):** Es un componente genérico y central de la plataforma Mycelium. En el arranque de la aplicación, este motor lee todos los archivos de configuración del DSL (específicamente los archivos `.sync`). Su única responsabilidad es escuchar las "Acciones" que se completan en el sistema y, basándose en las reglas del DSL, invocar los métodos correspondientes en los otros componentes Java (Conceptos).

3.  **Sincronizaciones (Archivos de Configuración `.sync`):** Son la esencia del DSL. Son archivos de texto que actúan como el "pegamento" declarativo. **No son código que se ejecuta directamente**, sino **instrucciones para el Motor de Sincronización**. Una sincronización define una regla de negocio, especificando qué acción de qué componente Java debe ser invocada cuando otra acción de otro componente se completa.

Este modelo permite modificar la lógica de negocio (cambiando las reglas en los archivos `.sync`) sin tener que recompilar o alterar el código de los componentes de negocio subyacentes.

#### **1.3. Modelo de Datos Subyacente (DSL y Mapeo a Código)**

El paradigma de Mycelium se sostiene sobre la separación de dos "fuentes de la verdad":

1.  **La lógica de negocio reside en el código Java.** La implementación de qué hace exactamente la acción `registrarUsuario` está escrita y probada por un desarrollador en `GestionUsuarios.java`.
2.  **La lógica de orquestación reside en el DSL.** El cuándo y por qué se debe llamar a `registrarUsuario` se define en un archivo `.sync`.

El **DSL** es el puente entre el mundo visual y el código:

*   **Archivos de Concepto (`.cpt`):** Actúan como un "manifiesto" o "archivo de cabecera" (header). Describen la interfaz de un componente Java ya existente, haciendo sus acciones y estados "descubribles" para la interfaz visual de Mycelium. Por ejemplo, un archivo `Usuario.cpt` le dice a la UI que existe una clase `GestionUsuarios.java` con una acción `registrar(String nombre, String email)`.
*   **Archivos de Sincronización (`.sync`):** Definen las conexiones. Un archivo de sincronización le dice al Motor: "Cuando la acción `pagoAceptado` del componente `ProcesadorPagos` se complete, invoca la acción `enviarPedido` del componente `GestionEnvios`".

El **mapeo** es crucial. La interfaz de Mycelium permite al usuario seleccionar visualmente un Concepto (ej. "Gestión de Envíos") y una de sus Acciones ("enviarPedido"). La herramienta guarda esta elección en el archivo `.sync` como una referencia de texto que el Motor de Sincronización usará en tiempo de ejecución para invocar, a través de reflexión o un registro de servicios, el método Java correspondiente.

El uso de **RDF/SPARQL** sigue siendo fundamental en este modelo. El Motor de Sincronización utiliza un grafo RDF para registrar el estado de todas las acciones (invocaciones y finalizaciones) y ejecuta consultas SPARQL para evaluar las complejas condiciones de la cláusula `where` de una sincronización antes de disparar una nueva acción.

#### **1.4. Flujo de Trabajo: Del Diseño a la Ejecución**

El ciclo de vida en Mycelium no es de "transpilación", sino de "configuración y orquestación":

1.  **Implementación (Desarrolladores/Arquitectos):** Se escriben y prueban los componentes de negocio en Java (`Conceptos`). Se crea un archivo `.cpt` para cada uno para que Mycelium los descubra.
2.  **Diseño y Orquestación (Desarrolladores/Analistas):** Usando la "Calculadora de Conceptos" de Mycelium, un usuario diseña un flujo de trabajo. Selecciona el Concepto "Pagos" y su acción "pagoAceptado", y lo conecta a la acción "enviarPedido" del Concepto "Envíos".
3.  **Generación de DSL:** La interfaz visual no genera código Java, sino que guarda esa conexión en un archivo de texto, `pago_sync.sync`.
4.  **Ejecución (Runtime):**
    *   La aplicación Spring Boot se inicia. El **Motor de Sincronización** carga todos los archivos `.cpt` y `.sync` en su registro.
    *   Una solicitud web invoca la acción `procesarPago()` en el componente `ProcesadorPagos.java`.
    *   Al finalizar con éxito, el componente `ProcesadorPagos` notifica al Motor que la acción `pagoAceptado` se ha completado.
    *   El Motor revisa su registro, encuentra la regla en `pago_sync.sync` que escucha `pagoAceptado`, y procede a invocar el método `enviarPedido()` en la instancia del componente `GestionEnvios.java`.

### **PARTE 2: MODELO DE ROLES Y PERMISOS**

La arquitectura de Mycelium, basada en la separación estricta del **Núcleo Funcional** y la **Capa Imperativa**, se refleja directamente en su sistema de roles y permisos. La plataforma no solo restringe el acceso, sino que adapta la interfaz para cada rol, simplificando la complejidad y enfocando a cada usuario en su área de contribución.

#### **2.1. Definición de Roles del Sistema**

Los roles principales están diseñados para mapear directamente a las responsabilidades dentro del patrón arquitectónico:

*   **🏛️ Arquitecto de Software (Architect):**
    *   **Responsabilidad Principal:** Es el diseñador y custodio del **Núcleo Funcional**. Su tarea es modelar el dominio de negocio a través de **Conceptos puros**.
    *   **Tareas Concretas:**
        *   Define la estructura de los **registros de estado inmutables** (ej. `UserState.java`) y las firmas de las **acciones puras** (ej. los métodos en `UserActions.java`).
        *   Crea y mantiene el **Catálogo de Conceptos** reutilizables como una librería de lógica de negocio pura.
        *   Gobierna la arquitectura, aprueba o rechaza solicitudes de cambio sobre el núcleo.

*   **🛠️ Desarrollador (Developer):**
    *   **Responsabilidad Principal:** Es el constructor que conecta el Núcleo Funcional con el mundo exterior. Trabaja principalmente en la **Capa Imperativa**.
    *   **Tareas Concretas:**
        *   Utiliza la "Calculadora Visual" de Mycelium para crear **Sincronizaciones** que orquestan las acciones de los Conceptos ya existentes.
        *   Implementa la **Capa Imperativa**, escribiendo los adaptadores necesarios (ej. `StateMapper` para JPA) y los puntos de entrada (ej. `Controllers` de API).
        *   Depura flujos de negocio utilizando el depurador visual de la plataforma.
        *   Consume los Conceptos del catálogo para construir la lógica de la aplicación.

*   **🧩 Compositor de Soluciones (Solution Composer):**
    *   **Responsabilidad Principal:** Un rol orientado al negocio (Product Owner, Analista de Negocio) que no interactúa con el código. Utiliza una interfaz de alto nivel en Mycelium para ensamblar **capacidades de negocio** pre-construidas (ej. "Gestión de Carrito de Compras", "Sistema de Notificaciones") y configurar sus reglas de negocio en lenguaje natural, sin ver la complejidad de los Conceptos y Sincronizaciones subyacentes.

*   **Otros Roles:** Se definen roles adicionales como **Ingeniero de QA**, **Ingeniero de Infraestructura**, etc., con dashboards y herramientas específicas para sus tareas, las cuales se detallan en sus respectivas secciones.

#### **2.2. Matriz de Permisos Detallada**

La siguiente matriz ilustra cómo la interfaz y los permisos se adaptan a cada rol, siguiendo la filosofía de "no mostrar" en lugar de "denegar".

| Funcionalidad | 🧩 Compositor | 🛠️ Desarrollador | 🏛️ Arquitecto |
| :--- | :---: | :---: | :---: |
| **Núcleo Funcional (Conceptos)** |
| Ver Lista de Conceptos | ❌ | ✅ | ✅ |
| Ver Detalles Técnicos (Estado/Acciones)| ❌ | ✅ (Lectura) | ✅ (Edición) |
| Crear/Editar Estructura de Concepto | ❌ | ❌ | ✅ |
| **Orquestación (Sincronizaciones)** |
| Ver Flujos de Negocio (Alto Nivel) | ✅ | ✅ | ✅ |
| Crear/Editar Sincronización (Visual) | ❌ | ✅ | ✅ |
| Ver DSL Generado (`.sync`) | ❌ | ✅ (Lectura) | ✅ (Edición) |
| **Capa Imperativa y Código** |
| Ver Código Java Generado/Mapeado | ❌ | ✅ | ✅ |
| Configurar Generación/Integración | ❌ | ✅ | ✅ |
| **Gestión y Configuración** |
| Configurar Reglas de Negocio | ✅ | ❌ | ❌ |
| Configurar Infraestructura/Backend | ❌ | 🔒 (Lectura) | ✅ |
| Gestionar Equipo y Roles | ❌ | ❌ | ✅ (Admin) |

#### **2.3. Interfaz de Gestión de Equipo**

Un panel de administración, accesible por el Arquitecto o un Administrador del proyecto, permite invitar a miembros y asignarles su rol principal. Esta asignación es fundamental, ya que define por completo la interfaz que cada usuario experimentará, desde los menús visibles hasta las acciones disponibles en cada pantalla, garantizando una experiencia optimizada.

#### **2.4. Flujo de Solicitudes de Cambio entre Roles**

El sistema está diseñado para facilitar la colaboración segura cuando los permisos se cruzan. Si un Desarrollador necesita una modificación en la estructura de un Concepto (una tarea del Arquitecto), la plataforma habilita un flujo de solicitud formal:

1.  **Solicitud Contextual:** El Desarrollador, desde la interfaz, intenta realizar una acción no permitida (ej. agregar un campo a un `UserState`). La UI le presenta un formulario para justificar su necesidad.
2.  **Notificación:** La solicitud se envía y notifica al Arquitecto responsable de ese Concepto.
3.  **Revisión:** El Arquitecto revisa la solicitud, el impacto en el diseño y puede aprobarla o rechazarla con comentarios.
4.  **Decisión y Aplicación:** Si se aprueba, el cambio se puede aplicar directamente, o se crea una tarea para que el Arquitecto la implemente, manteniendo siempre la integridad y el gobierno del diseño del Núcleo Funcional.

### **PARTE 3: PRODUCT OWNER**

El rol del Product Owner (PO) en Mycelium está completamente enfocado en la **gestión del valor de negocio** y la **estrategia del producto**. La plataforma le abstrae de la complejidad técnica y le proporciona herramientas de alto nivel para definir el "qué" y el "por qué", y para delegar el "cómo" a los equipos técnicos.

#### **3.1. Dashboard del Product Owner**

Es el centro de mando estratégico del PO. Al iniciar sesión, se le presenta un resumen visual del estado del producto y el progreso hacia los objetivos de negocio. No muestra detalles de código o sincronizaciones, sino métricas de valor.

*   **Widgets Principales:**
    *   **Progreso del Release Actual:** Un gráfico burn-up que muestra las funcionalidades completadas frente al plan, enfocado en "Capacidades de Negocio" entregadas.
    *   **Salud del Backlog:** Indicadores clave como "Nuevas Ideas", "Capacidades Listas para Refinar" y "Capacidades Listas para Desarrollo".
    *   **Roadmap del Producto:** Una vista de línea de tiempo con las principales Épicas planificadas para los próximos trimestres.
    *   **KPIs de Negocio (Opcional):** Si está configurado, muestra cómo las funcionalidades entregadas están impactando métricas clave del negocio (ej. % de conversión, tiempo de ciclo).
    *   **Acciones Rápidas:** Botones para "Gestionar Backlog" y "Dividir Nuevo Trabajo".

#### **3.2. Gestión del Backlog de Producto**

Esta es la herramienta principal del PO para definir y priorizar el trabajo. La interfaz está diseñada para ser visual e intuitiva, similar a un tablero de Trello o Jira, pero operando a un nivel de abstracción más alto.

*   **Niveles de Jerarquía:**
    1.  **Épicas:** Grandes iniciativas de negocio (ej. "Lanzamiento V2 de la Tienda").
    2.  **Capacidades:** Funcionalidades de negocio que componen una Épica (ej. "Sistema de Reseñas y Calificaciones", "Integración con Pasarela de Pago").
*   **Funcionalidades:**
    *   **Priorización Visual:** El PO puede arrastrar y soltar Épicas y Capacidades para ordenar el backlog.
    *   **Editor de Capacidades:** Un formulario simple donde el PO define el objetivo de una capacidad, su hipótesis de valor y los criterios de éxito desde una perspectiva de negocio.

#### **3.3. División de Trabajo en Tareas por Rol**

Esta es una de las herramientas más potentes para el PO en Mycelium. Una vez que una "Capacidad de Negocio" ha sido priorizada, el PO la descompone en tareas delegables sin necesidad de entender los detalles técnicos.

*   **Flujo de Delegación:**
    1.  El PO selecciona una Capacidad, por ejemplo, "Implementar Lista de Deseos".
    2.  Mycelium, basándose en plantillas predefinidas por el Arquitecto, sugiere un **"Plan de Trabajo Estándar"**:
        *   `[Tarea 1]` **Definir Requisitos Detallados** → Asignado a: `Rol: Analista de Requisitos`
        *   `[Tarea 2]` **Diseñar Nuevos Conceptos** → Asignado a: `Rol: Arquitecto`
        *   `[Tarea 3]` **Crear Sincronizaciones de Lógica** → Asignado a: `Rol: Desarrollador`
        *   `[Tarea 4]` **Diseñar y Ejecutar Plan de Pruebas** → Asignado a: `Rol: Ingeniero de QA`
        *   `[Tarea 5]` **Preparar Configuración de Despliegue** → Asignado a: `Rol: Ingeniero de Infra.`
    3.  El PO revisa el plan, puede añadir notas o ajustar prioridades, y lo confirma.
    4.  Automáticamente, Mycelium crea los ítems de trabajo correspondientes en los dashboards y backlogs de cada rol involucrado, ya vinculados a la Capacidad padre.

#### **3.4. Seguimiento de Progreso y Métricas**

El PO no necesita preguntar por el estado de las tareas. El progreso de los equipos técnicos se agrega automáticamente y se visualiza en su dashboard.

*   **Trazabilidad Automática:** Cuando un Analista marca un requisito como "Validado", o un Desarrollador completa una Sincronización, el sistema actualiza el porcentaje de completitud de la "Tarea" correspondiente.
*   **Vista de Desglose (Drill-Down):** El PO puede hacer clic en una Capacidad (ej. "Lista de Deseos: 45% completado") y ver el estado de cada una de las tareas delegadas:
    *   `Requisitos:` ✅ `Completado`
    *   `Diseño de Conceptos:` ✅ `Completado`
    *   `Sincronizaciones:` 🟡 `En Progreso`
    *   `Plan de Pruebas:` 🟡 `En Progreso`
    *   `Despliegue:` ⚪ `Pendiente`
*   **Alertas de Bloqueo:** Si una tarea se retrasa o es marcada como "Bloqueada" por un miembro del equipo, el PO recibe una notificación para poder facilitar una solución.

#### **3.5. Priorización y Roadmap Visual**

Para la planificación a largo plazo y la comunicación con stakeholders, el PO utiliza la vista de Roadmap.

*   **Interfaz de Roadmap:** Una vista de línea de tiempo (ej. trimestral) donde el PO puede arrastrar las **Épicas** desde el backlog.
*   **Comunicación Estratégica:** Esta vista no es para la planificación de sprints, sino para alinear a toda la organización sobre la dirección estratégica del producto, mostrando qué grandes iniciativas se abordarán en los próximos ciclos.

### **PARTE 4: ANALISTA DE REQUISITOS**

El Analista de Requisitos es el puente entre la visión de negocio del Product Owner y la implementación técnica. En Mycelium, este rol se encarga de traducir las "Capacidades de Negocio" de alto nivel en Historias de Usuario detalladas y Criterios de Aceptación accionables que guiarán el trabajo del Arquitecto y del Desarrollador.

#### **4.1. Dashboard del Analista**

El dashboard del Analista está diseñado para gestionar su flujo de trabajo de definición y validación.

*   **Widgets Principales:**
    *   **Capacidades Asignadas:** Una lista de las nuevas Capacidades de Negocio asignadas por el PO que requieren ser desglosadas en requisitos.
    *   **Requisitos en Borrador:** Trabajo en curso que aún no ha sido enviado a validación.
    *   **Requisitos en Validación:** Requisitos que están esperando la aprobación del PO y del Arquitecto.
    *   **Trazabilidad de Requisitos:** Una vista rápida que muestra el estado de la implementación (Conceptos, Sincronizaciones, Pruebas) de los requisitos ya aprobados, permitiendo identificar cuellos de botella.

#### **4.2. Crear y Gestionar Requisitos**

Este es el espacio de trabajo principal del Analista. Por cada "Capacidad de Negocio" asignada, el Analista crea uno o más documentos de Requisitos. Cada documento de Requisito es una entidad estructurada que contendrá las Historias de Usuario y los Criterios de Aceptación.

#### **4.3. Redacción de Historias de Usuario**

Dentro de un documento de Requisito, el Analista crea las Historias de Usuario utilizando una interfaz guiada que asegura consistencia y claridad.

*   **Formato Estructurado:** La UI presenta campos para seguir el formato estándar:
    *   **Como un** `[Selector de Rol/Persona ▼]` (ej. "Cliente Registrado", "Administrador de Tienda")
    *   **Quiero** `[Campo de texto para la acción]` (ej. "guardar un producto para verlo más tarde")
    *   **Para** `[Campo de texto para el beneficio]` (ej. "no perderlo y poder comprarlo en una futura visita")
*   **Consistencia de Roles:** El selector de "Rol/Persona" se alimenta de un catálogo central definido por el Arquitecto o PO, asegurando que todos en el equipo usen los mismos arquetipos de usuario.

#### **4.4. Definición de Criterios de Aceptación**

Para cada Historia de Usuario, el Analista define sus Criterios de Aceptación (CAs). La interfaz fomenta un formato estructurado tipo Gherkin (Dado, Cuando, Entonces) para facilitar la posterior creación de pruebas automatizadas.

*   **Interfaz de CAs:**
    *   Un editor de texto enriquecido o una lista de campos estructurados para cada CA.
    *   **Ejemplo de un CA para la historia de "guardar producto":**
        *   **Escenario:** `El usuario agrega el primer producto a su lista de deseos.`
        *   **Dado** `que el usuario "Juan" ha iniciado sesión y su lista de deseos está vacía.`
        *   **Cuando** `el usuario "Juan" visita la página del producto "Laptop Pro" y hace clic en el botón "Agregar a Lista de Deseos".`
        *   **Entonces** `el producto "Laptop Pro" debe aparecer en la sección "Mi Lista de Deseos" de su perfil.`
        *   **Y** `el ícono de la lista de deseos en la barra de navegación debe mostrar un contador con el número "1".`

#### **4.5. Trazabilidad Requisito → Concepto → Sincronización**

Una función clave de Mycelium es permitir al Analista sugerir la conexión entre los requisitos funcionales y los componentes técnicos, estableciendo una trazabilidad temprana.

*   **Panel de Sugerencias Técnicas:** Dentro del editor de requisitos, el Analista tiene un panel donde puede:
    *   **Sugerir Conceptos:** Vincular una Historia de Usuario a los Conceptos que cree que estarán involucrados. Por ejemplo, para la historia anterior, podría seleccionar `[Concepto: Lista de Deseos]` y `[Concepto: Producto]` del catálogo existente.
    *   **Sugerir Acciones/Sincronizaciones:** Describir en lenguaje natural las interacciones necesarias. Por ejemplo: "Cuando la acción `agregarProducto` del concepto `Lista de Deseos` sea exitosa, se debe invocar una acción en el concepto `Notificaciones` para confirmar al usuario."
*   **Impacto:** Estas sugerencias no implementan nada, pero crean "tareas fantasma" o placeholders en los backlogs del Arquitecto y del Desarrollador, estableciendo un enlace claro desde la necesidad de negocio a la solución técnica propuesta.

#### **4.6. Validación de Requisitos**

Una vez que el Analista considera que un Requisito está completo (con sus Historias de Usuario y CAs definidos), inicia el flujo de validación.

1.  **Solicitar Validación:** El Analista presiona un botón que bloquea el documento para edición y lo envía a la cola de revisión.
2.  **Revisión Multi-Rol:** Se notifica automáticamente a:
    *   El **Product Owner**, quien valida que los requisitos cumplen con el valor de negocio esperado de la Capacidad.
    *   El **Arquitecto**, quien valida la viabilidad técnica y la correcta sugerencia de Conceptos e interacciones.
3.  **Aprobación o Feedback:** Los revisores pueden aprobar el requisito o dejar comentarios para que el Analista realice ajustes.
4.  **Finalización:** Una vez aprobado por todas las partes, el estado del Requisito cambia a "Aprobado", y las tareas correspondientes en los backlogs de los otros roles se activan oficialmente, permitiendo que el trabajo de diseño técnico e implementación comience.

### **PARTE 5: ARQUITECTO DE SOFTWARE**

El Arquitecto de Software es el guardián de la integridad, calidad y legibilidad del sistema. Su dominio es el **Núcleo Funcional (Functional Core)**. En Mycelium, su labor no es escribir toda la implementación, sino diseñar la "forma" de la lógica de negocio, creando especificaciones claras y puras que los desarrolladores utilizarán para construir el sistema.

#### **5.1. Dashboard del Arquitecto**

El dashboard del Arquitecto es un centro de gobierno y diseño.

*   **Widgets Principales:**
    *   **Solicitudes de Cambio:** Cola de peticiones de los Desarrolladores que requieren modificaciones en la estructura de un Concepto.
    *   **Conceptos en Diseño:** Un espacio para los nuevos conceptos que aún no han sido publicados en el catálogo.
    *   **Salud de la Arquitectura:** Métricas clave como "Conceptos sin pruebas unitarias asociadas", "Conceptos con alta complejidad ciclomática (sugerida)" o "Sincronizaciones con dependencias circulares".
    *   **Catálogo de Conceptos:** Vista general de todos los conceptos, sus versiones y métricas de reutilización (cuántas sincronizaciones dependen de cada uno).

#### **5.2. Diseño de Conceptos**

Esta es la tarea principal del Arquitecto. Utiliza una interfaz visual (la "Calculadora de Conceptos") para definir la estructura de un Concepto. Este proceso no genera código Java directamente, sino el archivo de manifiesto (`.cpt`) que describe el contrato del Concepto.

*   **Flujo de Diseño:**
    1.  **Nombre y Propósito:** Se define el nombre del Concepto (ej. `Usuario`) y se documenta su responsabilidad única en el sistema.
    2.  **Definición del Estado:** Se especifican los campos que componen el estado del concepto. Siguiendo el principio de **Estado Inmutable**, lo que se define aquí corresponde a los campos de un `record` de Java. Por ejemplo:
        *   `name: String`
        *   `email: String`
        *   `registrationDate: Instant`
    3.  **Definición de Acciones:** Se definen las operaciones que pueden modificar dicho estado.

#### **5.3. Definición de Acciones y Resultados**

Para cada acción, el Arquitecto define su firma, siguiendo el principio de **Acciones Puras**.

*   **Interfaz de Creación de Acción:**
    *   **Nombre de la Acción:** Ej. `register`.
    *   **Entradas (Inputs):** Parámetros que recibe la función pura (ej. `name: String`, `email: String`).
    *   **Resultados:** Se definen los posibles desenlaces de la acción, siguiendo el patrón `ActionResult` y la interfaz corregida para el manejo de errores:
        1.  **Resultado de Éxito (`Success`):** Se especifica qué datos se devuelven si la acción es exitosa (ej. el `userId` del nuevo usuario).
        2.  **Resultados de Error (`Failure`):** Se definen uno o más casos de error con un nombre y una descripción (ej. `email_duplicado: "El email ya existe"`, `nombre_invalido: "El nombre es demasiado corto"`).

Este contrato asegura que el Desarrollador que implemente la lógica pura sabrá exactamente qué casos debe manejar, y el Desarrollador que use la acción en una Sincronización sabrá a qué resultados (éxito o diferentes errores) puede reaccionar.

#### **5.4. Configuración de Tipos de Datos**

Para mantener la consistencia en todo el sistema, el Arquitecto puede definir y gestionar tipos de datos personalizados. Por ejemplo, puede crear un tipo `EmailAddress` o `PhoneNumber` que encapsule su propia lógica de validación. Estos tipos pueden ser luego reutilizados en las definiciones de estado de múltiples Conceptos.

#### **5.5. Gobierno de la Arquitectura**

Mycelium proporciona al Arquitecto herramientas para mantener la calidad a largo plazo.

*   **Linter Arquitectónico:** Una herramienta automática que analiza los archivos `.cpt` y `.sync` en busca de anti-patrones, como un "Concepto Dios" (demasiadas responsabilidades) o dependencias circulares entre sincronizaciones, y emite advertencias.
*   **Gestión del Catálogo:** Permite versionar los Conceptos, marcarlos como "obsoletos" y visualizar su grafo de dependencias para entender el impacto de un posible cambio.
*   **Revisión de Solicitudes:** La interfaz centralizada para aprobar o rechazar las solicitudes de cambio de los Desarrolladores sobre el Núcleo Funcional.

#### **5.6. Configuración de Escalamiento y Rendimiento**

Aunque el Arquitecto trabaja en el Núcleo Funcional (puro), sus decisiones de diseño tienen implicaciones en el rendimiento. En Mycelium, puede añadir "pistas" o directivas de implementación en la definición de un Concepto.

*   **Ejemplos de Directivas:**
    *   **Para `UserState`:** `Estrategia de Carga: Completa en Caché` (sugiere al `Imperative Shell` que este estado es pequeño y puede ser cacheado).
    *   **Para `OrderState`:** `Estrategia de Carga: Parcial por ID` (sugiere que, debido a su tamaño, solo se deben cargar los datos necesarios para la acción en curso).
    *   **Para `PaymentState`:** `Requisito de Auditoría: Habilitar Event Sourcing` (indica al Shell que todas las modificaciones de este estado deben registrarse en un log de eventos).

#### **5.7. Patrones de Arquitectura Preconstruidos**

Para acelerar el diseño, el Arquitecto tiene acceso a una biblioteca de plantillas de Conceptos.

*   **Catálogo de Patrones:** En lugar de empezar de cero, puede instanciar un Concepto a partir de patrones comunes:
    *   **Entidad CRUD:** Crea un Concepto con las acciones estándar `create`, `read`, `update`, `delete`.
    *   **Agregado (Aggregate):** Un template para un root entity y sus relacionadas sub-entidades, siguiendo DDD principios.
    *   **Importar desde Catálogo:** Permite importar un Concepto puro y testeado desde una librería Maven compartida (`concepts-catalog`), promoviendo la reutilización a nivel de toda la organización.

### **PARTE 6: DESARROLLADOR**

El Desarrollador es el rol central que consume las especificaciones del Arquitecto y las traduce en lógica de orquestación funcional. Trabaja principalmente en la **Capa Imperativa (Imperative Shell)**, utilizando Mycelium como su principal herramienta para conectar los componentes del Núcleo Funcional y depurar los flujos de negocio.

#### **6.1. Dashboard del Desarrollador**

Este es el campamento base del Desarrollador, diseñado para la acción y la resolución de problemas.

*   **Widgets Principales:**
    *   **Tareas de Sincronización Asignadas:** Lista de requisitos funcionales (provenientes del Analista) que necesitan la creación o modificación de una Sincronización.
    *   **Mis Borradores:** Sincronizaciones en las que está trabajando actualmente.
    *   **Resultados de Pruebas Recientes:** Estado de las últimas ejecuciones de pruebas de integración relacionadas con sus flujos.
    *   **Estado de Mis Solicitudes de Cambio:** Seguimiento de las peticiones enviadas al Arquitecto para modificar el Núcleo Funcional.

#### **6.2. Constructor Visual de Sincronizaciones**

La herramienta principal del Desarrollador. Es una interfaz visual de nodos ("Calculadora de Conexiones") donde se define la lógica de orquestación.

*   **Paleta de Conceptos:** Una barra lateral con todos los Conceptos disponibles del catálogo, listos para ser arrastrados al lienzo.
*   **Lienzo de Orquestación:** El espacio principal donde el Desarrollador arrastra los nodos de Concepto.
*   **Conexión de Acciones:** El Desarrollador puede conectar visualmente los resultados de una acción (tanto de `Éxito` como los diferentes `Errores` definidos por el Arquitecto) con las entradas de otra acción en un concepto diferente.
*   **Mapeo de Datos:** Al crear una conexión, una interfaz permite mapear los datos de salida de la primera acción a las entradas requeridas por la segunda, con sugerencias y validación de tipos.

El resultado de este diseño visual es la generación o actualización de un archivo de texto `.sync`, que contiene la regla declarativa para el Motor de Sincronización.

#### **6.3. Asistente Paso a Paso para Conexiones**

Para sincronizaciones comunes (ej. responder a una petición web, manejar un error estándar), en lugar de usar el lienzo libre, el Desarrollador puede optar por un asistente que le hace preguntas simples y genera la sincronización. Esto acelera el trabajo para patrones repetitivos.

#### **6.4. Editor de DSL Avanzado**

Para máxima flexibilidad, el Desarrollador puede cambiar de la vista visual a un editor de texto que muestra el contenido del archivo `.sync`. Este editor cuenta con autocompletado y validación de sintaxis para los usuarios avanzados.

#### **6.5. Codificación de Implementaciones Personalizadas**

Esta tarea ocurre **fuera de Mycelium**, en el IDE del Desarrollador. Si el Arquitecto define un nuevo Concepto o una nueva acción, el Desarrollador recibe la especificación (el contrato definido en el archivo `.cpt`) y escribe la lógica de negocio pura dentro de la clase Java correspondiente, siguiendo las convenciones de la arquitectura (estado inmutable, funciones puras).

#### **6.6. Integración de Código Custom con el DSL**

Este es el puente entre el código Java y la plataforma Mycelium. Una vez que un Desarrollador ha implementado una nueva acción en una clase de Concepto, debe hacerla "visible" para el orquestador.

*   **Flujo de Integración:**
    1.  El Desarrollador escribe un nuevo método público en una clase `Concepto`.
    2.  Luego, actualiza el archivo manifiesto `Facturacion.cpt` para declarar esta nueva acción, sus entradas y sus posibles resultados (éxito/error).
    3.  Este cambio puede hacerse manualmente o a través de un plugin en el IDE que escanea el código y actualiza el `.cpt` automáticamente.
    4.  Una vez que el `.cpt` está actualizado y commiteado en Git, la nueva acción `enviarFacturaPorEmail` aparece inmediatamente en la paleta del Constructor Visual de Sincronizaciones.

#### **6.7. Depurador Visual de Flujos**

Basado en las ideas del paper sobre trazabilidad y procedencia, esta es una herramienta de diagnóstico fundamental.

*   **Funcionalidad:** Permite al Desarrollador buscar un flujo de ejecución específico (ej. por un ID de transacción o un ID de usuario y un rango de tiempo).
*   **Visualización:** La interfaz muestra un diagrama paso a paso de la ejecución real que ocurrió: qué sincronizaciones se activaron, qué datos fluyeron, y dónde ocurrió un fallo.

#### **6.8. Generación de Documentación Técnica**

Alineado con el objetivo de automatización, Mycelium facilita la creación de documentación.

*   **Documentación de Sincronización:** Desde el Constructor Visual, el Desarrollador puede hacer clic en "Generar Documento de Diseño". Mycelium utilizará una **plantilla personalizable** (definida por la organización) para generar un documento Markdown que describe el flujo, los conceptos que involucra, el mapeo de datos, la lógica condicional y los casos de error.

### **PARTE 7: INGENIERO DE PRUEBAS / QA**

El Ingeniero de Pruebas/QA en Mycelium es crucial para asegurar que la orquestación de la lógica de negocio y la Capa Imperativa funcionen según lo esperado. Dada la arquitectura de Núcleo Funcional puro, el rol de QA se enfoca principalmente en las **pruebas de aceptación e integración**, validando que los flujos de negocio completos se ejecuten correctamente.

#### **7.1. Dashboard de QA**

El dashboard de QA es el centro de control para la calidad de la plataforma.

*   **Widgets Principales:**
    *   **Historias de Usuario / Criterios de Aceptación Pendientes:** Lista de Criterios de Aceptación (CAs) que aún no tienen casos de prueba asociados.
    *   **Resultados de la Última Ejecución de Pruebas:** Resumen visual de la suite de pruebas más reciente.
    *   **Bugs Abiertos:** Integración con la herramienta de gestión de incidencias.
    *   **Cobertura de Trazabilidad:** Indicador de qué porcentaje de requisitos funcionales están cubiertos por pruebas.

#### **7.2. Creación de Casos de Prueba (Pruebas de Aceptación)**

El Ingeniero de QA traduce los Criterios de Aceptación definidos por el Analista en casos de prueba ejecutables que validan el flujo de negocio completo a través de la Capa Imperativa.

*   **Editor Visual de Pruebas:** La interfaz permite construir casos de prueba en un formato estructurado, similar a Gherkin, interactuando con los Conceptos y Acciones del sistema.

#### **7.3. Diseño de Escenarios de Prueba**

Cada escenario de prueba se construye conectando las acciones de los Conceptos y simulando el flujo de negocio.

*   **Definición de `Dado` (Contexto Inicial):** Se utiliza una interfaz para definir el estado inicial del sistema.
*   **Definición de `Cuando` (Acción Disparadora):** Se selecciona una acción de un Concepto o un conjunto de acciones que simulen el evento de inicio.
*   **Definición de `Entonces` (Verificación de Resultados):** Se define qué resultados deben esperarse en el sistema (estado de Conceptos, acciones invocadas, resultados de acciones).

#### **7.4. Ejecución de Pruebas desde la Plataforma**

Mycelium permite ejecutar los casos de prueba directamente desde la interfaz.

*   **Selección de Suite de Pruebas:** Se pueden agrupar casos de prueba en suites.
*   **Selección de Ambiente:** Opción para ejecutar las pruebas en diferentes entornos.
*   **Resultados en Tiempo Real:** Feedback visual del progreso y los resultados.

#### **7.5. Reportes de Cobertura y Resultados**

Tras la ejecución, Mycelium genera reportes detallados que conectan los resultados técnicos con los objetivos de negocio.

*   **Reportes de Ejecución:** Muestran cuáles Criterios de Aceptación pasaron y fallaron, con detalles específicos de los errores.
*   **Trazabilidad Inversa:** Permite al QA hacer clic en un test fallido y ver el requisito, la Historia de Usuario, y los Conceptos/Sincronizaciones asociados.
*   **Cobertura de Requisitos:** Reporte de cuántos requisitos funcionales están cubiertos por pruebas de aceptación automatizadas.

#### **7.6. Automatización de Pruebas de Regresión**

Los casos de prueba de aceptación se integran con el pipeline de CI/CD para ejecutar pruebas de regresión automáticamente.

*   **Programación:** La plataforma permite programar la ejecución automática de suites de pruebas.
*   **Alertas:** Notificaciones automáticas a los equipos si una suite de regresión falla.

#### **7.7. Validación de Criterios de Aceptación**

Una vez que un conjunto de pruebas de aceptación pasa consistentemente, el Ingeniero de QA puede validar el Criterio de Aceptación correspondiente.

*   **Marcado como Validado:** Al marcar un CA como "Validado", el sistema actualiza automáticamente el estado de la Historia de Usuario y del Requisito asociado.
*   **Firma Digital:** El sistema registra quién validó el CA y cuándo, aportando trazabilidad y auditabilidad.

### **PARTE 8: INGENIERO DE INFRAESTRUCTURA**

El Ingeniero de Infraestructura es el responsable de asegurar que los entornos donde se ejecutan las aplicaciones construidas con Mycelium sean estables, escalables, seguros y **resilientes**. Este rol gestiona la **Capa Imperativa (Imperative Shell)** desde el punto de vista operativo.

#### **8.1. Dashboard de Infraestructura**

Es el centro de operaciones para monitorear la salud de todo el ecosistema.

*   **Widgets Principales:**
    *   **Estado de los Entornos:** Un resumen en tiempo real del estado de los ambientes.
    *   **Historial de Despliegues:** Registro de los últimos despliegues y su estado.
    *   **Alertas Críticas:** Integración con sistemas de monitoreo para mostrar alertas activas.
    *   **Estado de Backups:** Muestra el estado del último respaldo, la fecha de la próxima ejecución y el resultado de la última prueba de restauración.

#### **8.2. Configuración de Ambientes**

Sección para definir y gestionar los distintos entornos de ejecución, especificando endpoints, credenciales y configuraciones de base de datos.

#### **8.3. Gestión de Variables de Entorno**

Bóveda segura para gestionar la configuración que varía entre entornos, manteniéndola fuera del control de versiones.

#### **8.4. Configuración de Bases de Datos**

Administración centralizada de las cadenas de conexión a la base de datos e integración con herramientas de migración de esquemas.

#### **8.5. Pipeline de Despliegue (CI/CD)**

Mycelium se integra con herramientas de CI/CD para orquestar y visualizar los despliegues.

*   **Configuración del Pipeline:** Se configura la conexión a la herramienta de CI/CD existente (por defecto, **Azure DevOps**).
*   **Orquestación de Despliegues:** Desde la interfaz de Mycelium, se pueden realizar acciones como disparar el pipeline de despliegue a un ambiente específico.
*   **Visualización de Logs:** Muestra en tiempo real los logs del pipeline mientras se ejecuta.

#### **8.6. Monitoreo y Alertas**

Centraliza la observabilidad del sistema, permitiendo embeber paneles de herramientas como Grafana y configurar reglas de alerta.

#### **8.7. Configuración de Escalamiento Automático**

Interfaz para implementar la estrategia de escalamiento definida por el Arquitecto, configurando reglas de auto-scaling.

#### **8.8. Gestión de Secretos y Credenciales**

Integración con bóvedas de secretos externas (como HashiCorp Vault) para la gestión segura de credenciales y claves de API, con auditoría de acceso.

#### **8.9. Respaldo y Recuperación ante Desastres (Backup & Disaster Recovery)**

*   **Política de Respaldos:** Interfaz para configurar la estrategia de backup (objetivos, frecuencia, retención, destino).
*   **Pruebas de Restauración Automatizadas:** Simula automáticamente restauraciones para verificar la integridad de los backups.
*   **Plan de Recuperación ante Desastres (DRP):** Botón con permisos de emergencia que activa un runbook automatizado para restaurar el servicio en un entorno secundario.

### **PARTE 9: INGENIERO DE SOPORTE TÉCNICO / MESA DE AYUDA**

Este rol es la primera línea de defensa y comunicación con el usuario final. Su objetivo es **diagnosticar problemas y comprender el comportamiento del sistema** de forma rápida y precisa. Las herramientas de Mycelium para este rol están enfocadas en la **introspección y la visibilidad**.

#### **9.1. Dashboard de Soporte**

Es el punto de entrada para la gestión de incidencias.

*   **Widgets Principales:**
    *   **Bandeja de Entrada de Tickets:** Integración con el sistema de ticketing de la empresa.
    *   **Búsqueda Universal de Flujos:** Permite encontrar ejecuciones por ID de usuario, email, ID de transacción.
    *   **Problemas Conocidos:** Acceso a una base de conocimiento.
    *   **Estado de los Sistemas de Producción:** Vista de alto nivel de la salud de los servicios.

#### **9.2. Diagnóstico de Problemas en Producción**

Es una versión de **solo lectura** y simplificada del "Depurador Visual de Flujos". El Ingeniero de Soporte puede ingresar un ID de usuario o transacción y ver la secuencia de eventos que ocurrieron, resaltando los errores.

#### **9.3. Explorador de Flujos de Usuario**

Permite entender el contexto de un problema viendo una línea de tiempo de todas las acciones iniciadas por un usuario específico.

#### **9.4. Análisis de Causa Raíz (RCA)**

Proporciona contexto adicional sobre las acciones fallidas: enlaces a la Sincronización responsable, el commit de Git asociado y problemas conocidos.

#### **9.5. Configuración de Parámetros del Sistema (Solo Lectura)**

Acceso de solo lectura a ciertos parámetros del sistema para informar a los clientes.

#### **9.6. Generación de Solicitudes de Nuevas Características**

Formulario estructurado para enviar solicitudes de características o reportes de bugs al backlog del Product Owner.

#### **9.7. Base de Conocimiento y Troubleshooting**

Integración con una base de conocimiento que sugiere artículos relevantes para errores específicos.

#### **9.8. Comunicación con Usuarios Finales**

Las herramientas de Mycelium empoderan al Ingeniero de Soporte para dar explicaciones claras y precisas a los usuarios.

### **PARTE 10: COMPOSITOR DE SOLUCIONES (NEGOCIO)**

Este rol (Product Owner, Analista de Negocio o experto en un dominio) es el corazón de la agilidad que Mycelium promete. El Compositor de Soluciones no necesita conocimientos técnicos; su objetivo es ensamblar, configurar y visualizar aplicaciones de negocio utilizando un conjunto de "capacidades" pre-construidas.

#### **10.1. Dashboard del Compositor**

Es un portal de bienvenida simple y orientado a la acción.

*   **Widgets Principales:**
    *   **Mis Soluciones:** Lista de las aplicaciones o soluciones configuradas previamente.
    *   **Crear Nueva Solución:** Asistente para empezar a construir una nueva aplicación.

#### **10.2. Catálogo de Capacidades**

Una vez que el Compositor elige una plantilla base (ej. "Tienda en Línea"), accede al catálogo de capacidades.

*   **Interfaz de Selección:** El usuario selecciona funcionalidades que desea incluir (ej. "Lista de deseos", "Reseñas"). Cada "capacidad" es un paquete de Conceptos y Sincronizaciones pre-configurados.

#### **10.3. Configuración de Reglas de Negocio**

Una vez seleccionadas las capacidades, el Compositor define su comportamiento a través de una interfaz en lenguaje natural.

*   **Formularios Intuitivos:** La interfaz presenta preguntas de negocio directas (ej. "¿Quién puede dejar reseñas?").
*   **Traducción Automática:** Las elecciones del Compositor se traducen internamente en parámetros para las Sincronizaciones.

#### **10.4. Visualización de Flujos (Sin Código)**

Para que el Compositor pueda validar que la aplicación se comportará como espera, Mycelium le presenta diagramas de flujo de alto nivel.

*   **Diagramas de Secuencia Simplificados:** Muestran la interacción entre el "Cliente" y "Tu Tienda" en términos de eventos de negocio, no técnicos.

#### **10.5. Generación de Solución**

La plataforma muestra un resumen de la aplicación configurada.

*   **Acción Final:** El Compositor presiona un botón como **"Enviar a Equipo Técnico para Construcción"**.
*   **Acción Interna:** Mycelium guarda la configuración en archivos DSL, crea una rama en Git y abre una Pull Request para revisión y despliegue.

### **PARTE 11: FLUJOS CORE DE LA HERRAMIENTA**

Esta sección detalla los flujos de trabajo de extremo a extremo para las tareas más importantes dentro de Mycelium, mostrando cómo los diferentes roles y herramientas colaboran para llevar una idea a la producción.

#### **11.1. Flujo Completo: Crear un Concepto**

Este es un flujo principal del **Arquitecto de Software** para expandir el Núcleo Funcional.

1.  **Inicio:** Desde su dashboard, el Arquitecto selecciona "Definir Conceptos" y luego "Crear Nuevo Concepto".
2.  **Definición de Estructura:** Define el `Nombre`, el `Propósito`, y el `Estado` (campos del record inmutable).
3.  **Definición de Acciones y Resultados:** Para el nuevo concepto, añade una acción. Define su `Nombre`, `Entradas` y los posibles `Resultados` (éxito y errores específicos).
4.  **Publicación del Contrato:** Al guardar, Mycelium crea o actualiza el archivo manifiesto `.cpt`.
5.  **Generación de Tarea:** El sistema crea automáticamente una tarea para un Desarrollador para implementar la lógica pura en Java.

#### **11.2. Flujo Completo: Crear una Sincronización**

Este es un flujo típico del **Desarrollador** para implementar una regla de negocio.

1.  **Inicio:** El Desarrollador toma una tarea y abre el "Constructor Visual de Sincronizaciones".
2.  **Diseño del Flujo:** Arrastra al lienzo los conceptos necesarios y los conecta.
3.  **Conexión de Éxito:** Conecta la salida `Éxito` de una acción a la entrada de otra, mapeando los datos.
4.  **Conexión de Errores:** Conecta la salida `Error` de una acción a una acción de `Web.respond` con un código de error específico.
5.  **Guardado del DSL:** Al guardar, se genera el archivo `.sync` con la regla declarativa.

#### **11.3. Flujo Completo: Manejo de Errores y Resultados**

Este flujo demuestra la robustez del modelo WYSIWID para manejar fallos de forma predecible.

1.  **Definición (Arquitecto):** Define los posibles estados de fallo de una acción en su contrato `.cpt`.
2.  **Implementación (Desarrollador):** Escribe la lógica pura en Java para devolver un `ActionResult.Failure` para los errores definidos.
3.  **Orquestación (Desarrollador):** En el Constructor Visual, cada acción expone múltiples puntos de salida (éxito y errores específicos). El desarrollador conecta estos para manejar todos los resultados.
4.  **Ejecución (Runtime):** El `SyncEngine` dispara las Sincronizaciones conectadas a la salida de error específica.

#### **11.4. Flujo Completo: Depuración y Troubleshooting**

Este flujo conecta a **Soporte Técnico** y **Desarrolladores**.

1.  **Reporte (Soporte):** Un ingeniero de soporte usa el "Explorador de Flujos" para encontrar la ejecución fallida y el error en lenguaje de negocio.
2.  **Escalada (Soporte):** El ingeniero crea un ticket de bug con el ID del flujo y datos de entrada.
3.  **Análisis (Desarrollador):** El Desarrollador usa el enlace del ticket para abrir el "Depurador Visual", viendo los detalles técnicos del fallo.
4.  **Solución (Desarrollador):** El Desarrollador corrige la Sincronización o solicita un cambio al Arquitecto.

#### **11.5. Flujo Completo: Pruebas y Validación**

Este es el ciclo de calidad que conecta a **Analistas**, **QA** y **PO**.

1.  **Definición (Analista):** El Analista escribe un Criterio de Aceptación (CA) en formato Gherkin.
2.  **Creación de Prueba (QA):** El Ingeniero de QA crea un caso de prueba automatizado a partir del CA, mapeando los pasos a las acciones del sistema.
3.  **Ejecución y Reporte (QA):** La prueba se ejecuta y, si falla, se genera un reporte. El desarrollador corrige el bug.
4.  **Validación (QA):** Cuando la prueba pasa, el QA marca el CA como "Validado".
5.  **Visibilidad (PO):** El PO ve el progreso de la "Capacidad de Negocio" actualizado automáticamente.

### **PARTE 12: CATÁLOGO Y PLANTILLAS**

La reutilización y la estandarización son pilares fundamentales de Mycelium. Esta sección describe cómo la plataforma facilita la creación, gestión y consumo de activos reutilizables.

#### **12.1. Biblioteca de Conceptos Reutilizables**

Repositorio central donde los Arquitectos publican y gestionan los componentes del **Núcleo Funcional** (Conceptos puros y testeados). Se distribuyen como artefactos Maven (JARs).

#### **12.2. Plantillas de Sincronizaciones Comunes**

Catálogo para Desarrolladores con soluciones predefinidas para patrones de orquestación recurrentes (ej. "Verificar autenticación", "Enviar notificación"), acelerando la creación de flujos de negocio.

#### **12.3. Patrones de Arquitectura**

Biblioteca de blueprints para Arquitectos, con plantillas de alto nivel que encapsulan configuraciones de Conceptos y Sincronizaciones para implementar patrones como "Microservicio Básico" o "CQRS".

#### **12.4. Importar/Exportar Componentes**

Mecanismos para importar librerías de Conceptos y Sincronizaciones a un proyecto, y para exportar los componentes de un proyecto como una nueva librería reutilizable.

#### **12.5. Gestión de Plantillas de Documentos**

Esta sección aborda la capacidad de Mycelium para generar documentación formalizada y consistente.

*   **Repositorio Central:** Mycelium mantiene un repositorio de plantillas de documentos en formato Markdown con placeholders.
*   **Tipos de Plantillas:**
    *   **Documento de Requisitos (RDD):** Para el **Analista de Requisitos**. La plantilla se rellena automáticamente con todas las Historias de Usuario y Criterios de Aceptación.
    *   **Documento de Arquitectura:** Para el **Arquitecto**. Incluye placeholders para los Conceptos, su estado, acciones y un grafo visual de dependencias.
    *   **Documento de Diseño Técnico:** Para el **Desarrollador**. Describe el flujo de una Sincronización específica.
    *   **Plan de Pruebas:** Para el **Ingeniero de QA**. La plantilla se rellena con los Criterios de Aceptación y los escenarios de prueba.
    *   **Notas de Lanzamiento:** Plantillas para comunicar nuevas funcionalidades.
*   **Generación:** Desde cualquier vista relevante, un usuario puede seleccionar "Generar Documento" y elegir una plantilla.

### **PARTE 13: GESTIÓN DE VERSIONES (GIT)**

Mycelium se apoya en Git como su sistema subyacente de control de versiones, pero lo abstrae de manera inteligente para cada rol. La plataforma actúa como una **interfaz gráfica y semántica sobre Git**, gestionando los archivos DSL (`.cpt` y `.sync`).

#### **13.1. Estructura del Repositorio**

El repositorio Git del proyecto contiene principalmente los archivos que describen la orquestación y los conceptos (DSL).

*   **Ejemplo de Estructura de Proyecto en Git:**
    ```text
    /mi-proyecto-iaflow
    ├── .git/
    ├── studio.config.json
    ├── src/
    │   ├── dsl/
    │   │   ├── concepts/
    │   │   │   ├── user.cpt
    │   │   │   └── product.cpt
    │   │   └── syncs/
    │   │       ├── auth_syncs.sync
    │   │       └── order_flow.sync
    │   └── java-config/
    └── README.md
    ```
*   **Nota:** El código Java generado se maneja como un artefacto derivado.

#### **13.2. Flujo de Trabajo por Rol (Abstracción de Git)**

Mycelium abstrae la complejidad de Git, presentando una metáfora adecuada para el modelo mental de cada rol:

*   **🧩 Compositor de Soluciones (Metáfora: "Borradores y Publicaciones")**
    *   **Inicio de Trabajo:** Mycelium crea automáticamente una rama aislada de Git (ej. `feature/draft-compositor-tienda-v2`).
    *   **Guardado:** Cada configuración o cambio se traduce en un `git commit` automático.
    *   **Envío a Revisión:** Crea una Pull Request (PR) o Merge Request (MR).

*   **🛠️ Desarrollador (Metáfora: "Git Completo con Ayudas Visuales")**
    *   Trabaja con ramas Git de forma explícita, pero con herramientas visuales.
    *   Puede crear y cambiar de ramas, y "sincronizar" su trabajo.
    *   Sus cambios en el Constructor Visual se traducen en modificaciones a los archivos `.sync`.

*   **🏛️ Arquitecto de Software (Metáfora: "Gobierno y Gestión de Línea Principal")**
    *   Control total sobre el flujo de Git, incluyendo la gestión de ramas principales y la revisión de Pull Requests.
    *   Mycelium le proporciona herramientas visuales de `diff` y `merge` a nivel de DSL.

#### **13.3. Branching y Merging Visual**

Mycelium ofrece una representación gráfica del estado de Git, haciendo que las operaciones complejas sean más accesibles.

*   **Visualizador de Ramas:** Una vista tipo grafo que muestra el historial de ramas.
*   **Gestión de Pull Requests:** Permite revisar, comentar y aprobar fusiones de forma visual.

#### **13.4. Resolución de Conflictos**

Cuando se producen conflictos en los archivos DSL (`.cpt` o `.sync`), Mycelium ofrece una herramienta de resolución semántica.

*   **Merge Tool Semántico:** En lugar de mostrar líneas de texto en conflicto, el sistema identifica conflictos en la "definición de una acción" o en el "mapeo de una conexión", y presenta opciones para resolver el conflicto de forma guiada.

#### **13.5. Historial y Auditoría**

Toda la actividad en Mycelium es trazable y auditable gracias a Git.

*   **Historial Visual:** Una interfaz que muestra el historial de `commits` para los archivos `.cpt` y `.sync`.
*   **Trazabilidad Completa:** Permite auditar cualquier cambio en la lógica de orquestación, desde la configuración de negocio hasta la definición de un Concepto.

### **PARTE 14: GENERACIÓN DE CÓDIGO**

Esta sección aborda cómo Mycelium, a partir de las definiciones en DSL (`.cpt` y `.sync`), orquesta la **Capa Imperativa (Imperative Shell)**. Mycelium **NO genera el código Java de implementación de la lógica de negocio pura** de los Conceptos, sino que genera el código "pegamento" y la infraestructura que permite que esos Conceptos pre-existentes sean orquestados por el `SyncEngine`.

#### **14.1. Configuración del Generador**

Los Desarrolladores y Arquitectos utilizan una interfaz de configuración para definir cómo se generará la Capa Imperativa.

*   **Detalles del Proyecto:** `Nombre del Proyecto`, `Paquete Base`, `Framework de Backend` (ej. Spring Boot), `Base de Datos`.
*   **Opciones de Generación/Integración:** Se seleccionan los componentes que Mycelium debe generar o integrar:
    *   **Orquestación (Sincronizaciones):** Clases Java que registran las reglas `.sync` con el `SyncEngine`.
    *   **Mapeo de Conceptos (Adaptadores JPA):** Entidades JPA y mappers que traducen entre los records de estado inmutables y las entidades de persistencia.
    *   **Concepto Web (Bootstrap):** Controladores REST que actúan como la interfaz externa.
    *   **Documentación de API:** Genera la documentación OpenAPI/Swagger.
    *   **Pruebas de Integración:** Genera test suites básicas.
    *   **Configuración de Contenedores:** Archivos `docker-compose.yml`.

#### **14.2. Vista Previa de Código**

Antes de ejecutar la generación, Mycelium presenta una vista previa de la estructura del proyecto y el código que será generado o modificado.

*   **Estructura de Directorios:** Muestra una jerarquía de carpetas que contendrá el código generado.
*   **Archivos Clave:**
    *   `ConceptInterfaces.java`: Interfaces de los Conceptos (basadas en los `.cpt`), que actúan como contratos para las implementaciones Java manuales.
    *   `WishlistSyncs.java`: Clase Java generada que registra las reglas definidas en `wishlist_syncs.sync`.
    *   `SyncEngine.java`: El código generado para el propio motor.
    *   Entidades JPA y Repositorios que reflejan el estado inmutable del Concepto.

#### **14.3. Integración con Proyecto Existente**

Mycelium está diseñado para integrarse de forma flexible con proyectos Java existentes.

*   **Detección Automática:** Detecta la estructura de un proyecto Maven o Gradle.
*   **Modos de Integración:** `Agregar como Módulo Separado`, `Agregar al Código Existente`, `Solo Generar Código`.
*   **Vista Previa de Cambios:** Muestra un `diff` detallado de los archivos que serán creados o modificados.

#### **14.4. Mapeo de Conceptos a Entidades Existentes**

Cuando se integra en un proyecto existente, Mycelium facilita el mapeo entre las definiciones de Conceptos y las entidades existentes.

*   **Sugerencias de Mapeo:** Escanea el código Java y sugiere mappings entre Conceptos y entidades JPA.
*   **Detección de Inconsistencias:** Resalta si una entidad existente no coincide con la definición de estado de un Concepto.

#### **14.5. Personalización de Templates**

Para adaptarse a los estándares de codificación, Mycelium permite personalizar los templates de generación.

*   **Templates Personalizados:** Los Desarrolladores o Arquitectos pueden proporcionar sus propios templates (ej. con Freemarker o Velocity) para controlar el código Java exacto que se genera.

### **PARTE 15: ADMINISTRACIÓN DEL SISTEMA**

Esta sección describe las funcionalidades de administración global de la plataforma Mycelium, que son gestionadas por un rol de **Administrador del Sistema**. Estas configuraciones afectan a toda la instancia de Mycelium, no a un único proyecto.

#### **15.1. Configuración Global de la Plataforma**

Es el panel de control principal para configurar el comportamiento de la propia herramienta Mycelium.

*   **Configuraciones Principales:**
    *   **Integración con Proveedor de Git:** Configura la conexión con el servicio de control de versiones.
    *   **Integración con Repositorio de Artefactos:** Establece la conexión con el gestor de artefactos.
    *   **Configuración de Notificaciones Globales:** Configura el servidor SMTP o la integración con servicios como Slack o MS Teams.

#### **15.2. Gestión de Proyectos**

Desde una vista de administrador, se pueden gestionar todos los proyectos que se están construyendo con Mycelium.

*   **Creación de Proyectos:** Un administrador puede crear un nuevo proyecto.
*   **Asignación de Propietarios:** Para cada proyecto, se asigna al menos un "Propietario de Proyecto" o "Arquitecto Líder".
*   **Archivado y Eliminación:** Permite archivar o eliminar proyectos.

#### **15.3. Auditoría y Logs**

Mycelium mantiene un registro de auditoría completo de todas las acciones administrativas y eventos importantes a nivel de plataforma.

*   **Registro de Auditoría:** Muestra un log cronológico de eventos.
*   **Análisis de Uso:** Proporciona métricas sobre el uso de la plataforma.

#### **15.4. Backup y Recuperación de la Plataforma**

Este proceso se centra en respaldar la propia configuración de Mycelium.

*   **Respaldo de Configuración:** Permite programar respaldos de toda la configuración de la instancia de Mycelium.
*   **Recuperación:** Proporciona un mecanismo para restaurar esta configuración.

#### **15.5. Integraciones Externas**

Un panel centralizado para gestionar las conexiones con todas las herramientas externas del ecosistema de desarrollo.

*   **Panel de Integraciones:** Una vista donde se pueden añadir, configurar y probar las conexiones con:
    *   Proveedores de Git.
    *   Herramientas de CI/CD (Jenkins, **Azure DevOps**, GitLab CI, GitHub Actions, etc.).
    *   Sistemas de Ticketing y Gestión de Proyectos.
    *   Plataformas de Monitoreo.
    *   Herramientas de Notificación.

### **PARTE 16: IMPLEMENTACIÓN VISUAL DE REFERENCIA (BOCETOS)**

Los principios, patrones y flujos de rol descritos en esta especificación de diseño UX tienen una representación visual detallada en forma de bocetos. Estos bocetos sirven como una guía visual de bajo nivel para la implementación y se pueden encontrar en el siguiente documento:

*   **Documento de Bocetos:** `docs/información-de-investigación/diseño-de-interfaces.md`

Este documento de bocetos debe ser consultado por los equipos de desarrollo y diseño como la principal referencia visual que acompaña a esta especificación.
