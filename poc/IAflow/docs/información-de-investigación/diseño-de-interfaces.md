ahora necesito que mejores, completes y perfecciones de la forma más profesional posible toda esa información de forma estructurada,
Dame la respuesta en varias  partes para que lo pueda componer con copy paste. Adicionalmente, en dónde quedan las ventanas o acciones que harían los siguientes roles?: 
+ Analista de requisitos (por ejemplo la ventana de crear requisito con: historia de usuario y criterios de aceptación)
+ Ingeniero de infraestructura (Cómo configurar los ambientes para el despliegue más otras acciones necesarias de este rol en la herramienta).
+ Ingeniero de pruebas/QA (Cómo crear los casos de prueba (Pruebas de aceptación) y cómo probarlos desde la plataforma)
+ Ingeniero de soporte técnico/mesa de ayuda (Cómo diagnosticar los problemas que ocurran en las soluciones generadas por esta herramienta para cuando el cliente finalrequiera una explicación,
cómo configurar los parámetros del sistema, cómo generar solicitudes para nuevas características)
+ Desarrollador (complemento a lo que ya existe): Cómo procede a codificar la implementación de un concepto y una sincronización para luego integrarla con el DSL?
+ Arquitecto de software (Complemento a lo que ya existe): Cómo procede a activar una nueva forma de escalamiento cuando el sistema no tenga la capacidad de aguantar la carga transaccional?
+ Product Owner: Cómo la herramienta le apoya para dividir el trabajo en tareas delegables a cada rol?

Tampoco queda claro cómo integrar los fragmentos de código asociados a los conceptos y sincronizaciones que se integrarán al DSL, cuál sería el flujo de trabajo para ello?

Adiciona todo esto por favor y su estrategia operativa.

# Calculadora de Conceptos y Sincronizaciones

Una interfaz visual donde construyes todo con clics, selectores y formularios. El DSL se genera automáticamente detrás de escena.

---

## Flujo 1: Crear un Concepto Nuevo

```
┌─────────────────────────────────────────────────────────────────┐
│  📦 CREAR CONCEPTO                                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Nombre: [Lista de Deseos_______]                               │
│                                                                 │
│  Propósito (¿para qué sirve?):                                  │
│  [Guardar productos para comprar después___________]            │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  📊 DATOS QUE GUARDA:                                           │
│                                                                 │
│  ┌────────────────┬─────────────────┬──────────┐               │
│  │ Nombre         │ Tipo            │          │               │
│  ├────────────────┼─────────────────┼──────────┤               │
│  │ propietario    │ [Usuario ▼]     │ [🗑️]     │               │
│  │ productos      │ [Lista de... ▼] │ [🗑️]     │               │
│  │ fechaAgregado  │ [Fecha/Hora ▼]  │ [🗑️]     │               │
│  └────────────────┴─────────────────┴──────────┘               │
│                                                                 │
│  [+ Agregar dato]                                               │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  ⚡ ACCIONES QUE PUEDE HACER:                                   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ➕ Agregar producto                              [Editar]│   │
│  │ ➖ Quitar producto                               [Editar]│   │
│  │ 🗑️ Vaciar lista                                  [Editar]│   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [+ Agregar acción]                                             │
│                                                                 │
│                                    [Cancelar] [✓ Crear Concepto]│
└─────────────────────────────────────────────────────────────────┘
```

**Al hacer clic en [+ Agregar acción]:**

```
┌─────────────────────────────────────────────────────────────────┐
│  ⚡ NUEVA ACCIÓN                                                │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Nombre de la acción: [_______________________]                 │
│                                                                 │
│  ¿Qué datos necesita recibir?                                   │
│  ┌──────────────┬─────────────────┐                            │
│  │ Nombre       │ Tipo            │                            │
│  ├──────────────┼─────────────────┤                            │
│  │ [producto__] │ [Producto ▼]    │  [🗑️]                      │
│  └──────────────┴─────────────────┘                            │
│  [+ Agregar entrada]                                            │
│                                                                 │
│  ¿Qué devuelve cuando funciona bien?                            │
│  ○ Nada                                                         │
│  ● Confirmación de éxito                                        │
│  ○ Un dato: [____________] de tipo [______▼]                    │
│                                                                 │
│  ¿Puede fallar?                                                 │
│  ● Sí   ○ No                                                    │
│                                                                 │
│  ¿Cuándo falla?                                                 │
│  ☑ El producto ya está en la lista                              │
│  ☑ La lista está llena                                          │
│  ☐ Otro: [________________________]                             │
│                                                                 │
│                                         [Cancelar] [✓ Agregar]  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 2: Crear una Sincronización (Constructor Visual)

```
┌─────────────────────────────────────────────────────────────────┐
│  🔗 CREAR CONEXIÓN ENTRE CONCEPTOS                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Nombre: [Agregar a lista cuando usuario lo pide___]            │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  📥 CUANDO PASE ESTO:                                           │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  Concepto: [Web (solicitud) ▼]                                  │
│  Acción:   [Solicitud recibida ▼]                               │
│                                                                 │
│  Con estos datos:                                               │
│  ┌────────────────┬─────────────────────────────────┐          │
│  │ método         │ = "agregar_a_lista"             │          │
│  │ idProducto     │ → guardar como "elProducto"     │          │
│  │ token          │ → guardar como "elToken"        │          │
│  └────────────────┴─────────────────────────────────┘          │
│                                                                 │
│  [+ Agregar otra condición]                                     │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  ⚡ ENTONCES HACER ESTO:                                        │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  Concepto: [JWT ▼]                                              │
│  Acción:   [Verificar token ▼]                                  │
│                                                                 │
│  Usando:                                                        │
│  ┌────────────────┬─────────────────────────────────┐          │
│  │ token          │ ← usar "elToken"                │          │
│  └────────────────┴─────────────────────────────────┘          │
│                                                                 │
│  [+ Agregar otra acción]                                        │
│                                                                 │
│                                      [Cancelar] [✓ Crear Conexión]│
└─────────────────────────────────────────────────────────────────┘
```

**Constructor simplificado estilo "bloques":**

```
┌─────────────────────────────────────────────────────────────────┐
│  🧩 CONSTRUCTOR DE CONEXIONES                                   │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Arrastra bloques para construir tu conexión:                   │
│                                                                 │
│  BLOQUES DISPONIBLES:          TU CONEXIÓN:                     │
│  ┌─────────────────┐          ┌─────────────────────────────┐  │
│  │ 📥 Disparadores │          │                             │  │
│  ├─────────────────┤          │  ┌───────────────────────┐  │  │
│  │ Web: Solicitud  │ ──────►  │  │ 📥 Web: Solicitud     │  │  │
│  │ Usuario: Login  │          │  │    método = "agregar" │  │  │
│  │ Orden: Completa │          │  └───────────┬───────────┘  │  │
│  │ Producto: Cambia│          │              │              │  │
│  └─────────────────┘          │              ▼              │  │
│                               │  ┌───────────────────────┐  │  │
│  ┌─────────────────┐          │  │ 🔐 JWT: Verificar     │  │  │
│  │ 🔐 Verificación │ ──────►  │  │    token ← elToken    │  │  │
│  ├─────────────────┤          │  └───────────┬───────────┘  │  │
│  │ JWT: Verificar  │          │              │              │  │
│  │ Password: Valid.│          │              ▼              │  │
│  └─────────────────┘          │  ┌───────────────────────┐  │  │
│                               │  │ ➕ Lista: Agregar     │  │  │
│  ┌─────────────────┐          │  │    producto ← elProd  │  │  │
│  │ ⚡ Acciones     │ ──────►  │  └───────────────────────┘  │  │
│  ├─────────────────┤          │                             │  │
│  │ Lista: Agregar  │          └─────────────────────────────┘  │
│  │ Lista: Quitar   │                                           │
│  │ Notif: Enviar   │          [🗑️ Limpiar] [✓ Guardar]         │
│  └─────────────────┘                                           │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 3: Asistente Paso a Paso

```
┌─────────────────────────────────────────────────────────────────┐
│  🧙 ASISTENTE: CREAR CONEXIÓN                        Paso 1 de 4│
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué quieres que pase?                                         │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ○ Cuando llegue una solicitud web                       │   │
│  │ ● Cuando un usuario haga algo                           │   │
│  │ ○ Cuando cambie un producto                             │   │
│  │ ○ Cuando se complete una orden                          │   │
│  │ ○ Otro...                                               │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                           [Cancelar] [Siguiente →]│
└─────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────┐
│  🧙 ASISTENTE: CREAR CONEXIÓN                        Paso 2 de 4│
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué acción del usuario?                                       │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ○ Se registra                                           │   │
│  │ ○ Inicia sesión                                         │   │
│  │ ● Elimina su cuenta                                     │   │
│  │ ○ Actualiza su perfil                                   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                      [← Anterior] [Siguiente →] │
└─────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────┐
│  🧙 ASISTENTE: CREAR CONEXIÓN                        Paso 3 de 4│
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué debe pasar entonces?                                      │
│                                                                 │
│  ☑ Eliminar su lista de deseos                                  │
│  ☑ Eliminar sus notificaciones                                  │
│  ☐ Eliminar sus órdenes                                         │
│  ☐ Enviar correo de despedida                                   │
│  ☐ Otro: [________________________]                             │
│                                                                 │
│                                      [← Anterior] [Siguiente →] │
└─────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────┐
│  🧙 ASISTENTE: CREAR CONEXIÓN                        Paso 4 de 4│
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ✅ ¡Listo! Esto es lo que se creará:                           │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │   Cuando: Usuario elimina su cuenta                     │   │
│  │                    │                                    │   │
│  │                    ▼                                    │   │
│  │   ┌────────────────────────────────┐                   │   │
│  │   │ Eliminar lista de deseos      │                   │   │
│  │   │ Eliminar notificaciones       │                   │   │
│  │   └────────────────────────────────┘                   │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  Nombre de esta conexión:                                       │
│  [Limpiar datos al eliminar usuario_____]                       │
│                                                                 │
│                                      [← Anterior] [✓ Crear]     │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 4: Depurador Visual Simplificado

```
┌─────────────────────────────────────────────────────────────────┐
│  🔍 ¿QUÉ PASÓ?                                                  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Buscar problema:                                               │
│                                                                 │
│  Usuario: [usuario@email.com________▼]                          │
│  Fecha:   [Hoy ▼]  Hora: [14:00▼] a [15:00▼]                    │
│                                                                 │
│  [🔎 Buscar]                                                    │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Resultado visual:**

```
┌─────────────────────────────────────────────────────────────────┐
│  🔍 HISTORIAL DE ACCIONES                                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Encontré 3 flujos para este usuario:                           │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 📋 14:23 - Agregar producto a lista                     │   │
│  │                                                         │   │
│  │    Solicitud web                                        │   │
│  │         │                                               │   │
│  │         ▼                                               │   │
│  │    ✅ Verificar token                                   │   │
│  │         │                                               │   │
│  │         ▼                                               │   │
│  │    ✅ Agregar a lista ──────────────┐                   │   │
│  │         │                           │                   │   │
│  │         ▼                           ▼                   │   │
│  │    ✅ Respuesta OK          ⚠️ Orden completada         │   │
│  │                                     │                   │   │
│  │                                     ▼                   │   │
│  │                             ❌ Lista vaciada            │   │
│  │                                                         │   │
│  │    [Ver detalles] [🐛 Reportar problema]                │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 📋 14:15 - Iniciar sesión                    ✅ Todo OK │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Al hacer clic en "🐛 Reportar problema":**

```
┌─────────────────────────────────────────────────────────────────┐
│  🐛 DETECTAR PROBLEMA                                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Cuál fue el problema?                                         │
│                                                                 │
│  ○ No debió pasar nada                                          │
│  ○ Faltó algo                                                   │
│  ● Pasó algo que no debía                                       │
│                                                                 │
│  Marca lo que estuvo mal:                                       │
│                                                                 │
│    Solicitud web                                                │
│         │                                                       │
│         ▼                                                       │
│    ○ Verificar token                                            │
│         │                                                       │
│         ▼                                                       │
│    ○ Agregar a lista ──────────────┐                           │
│         │                           │                           │
│         ▼                           ▼                           │
│    ○ Respuesta OK          ○ Orden completada                  │
│                                     │                           │
│                                     ▼                           │
│                             ● Lista vaciada  ◄── ¡ESTO!        │
│                                                                 │
│                                           [Analizar problema]   │
└─────────────────────────────────────────────────────────────────┘
```

**Solución sugerida:**

```
┌─────────────────────────────────────────────────────────────────┐
│  💡 SOLUCIÓN ENCONTRADA                                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Problema:                                                      │
│  La conexión "Vaciar lista al comprar" está mal configurada.    │
│  Vacía TODA la lista cuando se compra CUALQUIER cosa.           │
│                                                                 │
│  Solución:                                                      │
│  Cambiarla para que solo quite el producto comprado.            │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ANTES:                      DESPUÉS:                    │   │
│  │                                                         │   │
│  │ Cuando: Orden completa      Cuando: Orden completa      │   │
│  │ Hacer:  Vaciar lista   →    Hacer:  Quitar producto     │   │
│  │         (toda)                      (solo el comprado)  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [Aplicar solución] [Modificar manualmente] [Ignorar]          │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 5: Panel de Control Principal

```
┌─────────────────────────────────────────────────────────────────┐
│  🏠 MI APLICACIÓN                                               │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │  📦          │  │  🔗          │  │  📊          │          │
│  │  8           │  │  24          │  │  🟢          │          │
│  │  Conceptos   │  │  Conexiones  │  │  En línea    │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│                                                                 │
│  ACCIONES RÁPIDAS:                                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ [+ Nuevo Concepto]  [+ Nueva Conexión]  [🔍 Depurar]   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  MIS CONCEPTOS:                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 👤 Usuario        │ 4 acciones │ 6 conexiones  [Editar]│   │
│  │ 🔐 Contraseña     │ 3 acciones │ 4 conexiones  [Editar]│   │
│  │ 📝 Perfil         │ 2 acciones │ 3 conexiones  [Editar]│   │
│  │ 💝 Lista Deseos   │ 3 acciones │ 5 conexiones  [Editar]│   │
│  │ 📦 Producto       │ 5 acciones │ 8 conexiones  [Editar]│   │
│  │ 🛒 Carrito        │ 4 acciones │ 6 conexiones  [Editar]│   │
│  │ 📋 Orden          │ 3 acciones │ 7 conexiones  [Editar]│   │
│  │ 🔔 Notificación   │ 4 acciones │ 5 conexiones  [Editar]│   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 6: Ver y Editar Conexiones de un Concepto

```
┌─────────────────────────────────────────────────────────────────┐
│  💝 LISTA DE DESEOS - Conexiones                                │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué activa acciones en Lista de Deseos?                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │  📥 Web: Solicitud "agregar"                            │   │
│  │       │                                                 │   │
│  │       └──► Lista: Agregar producto              [Editar]│   │
│  │                                                         │   │
│  │  📥 Web: Solicitud "quitar"                             │   │
│  │       │                                                 │   │
│  │       └──► Lista: Quitar producto               [Editar]│   │
│  │                                                         │   │
│  │  📥 Orden: Completada                                   │   │
│  │       │                                                 │   │
│  │       └──► Lista: Quitar producto (comprado)    [Editar]│   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ¿Qué pasa después de acciones en Lista de Deseos?              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │  Lista: Agregar producto                                │   │
│  │       │                                                 │   │
│  │       └──► Web: Responder OK                    [Editar]│   │
│  │                                                         │   │
│  │  Lista: Agregar (error: ya existe)                      │   │
│  │       │                                                 │   │
│  │       └──► Web: Responder Error                 [Editar]│   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [+ Nueva conexión para Lista de Deseos]                        │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 7: Editar una Conexión (Formulario Simple)

```
┌─────────────────────────────────────────────────────────────────┐
│  ✏️ EDITAR CONEXIÓN                                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Nombre: [Agregar producto a lista________________]             │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  📥 SE ACTIVA CUANDO:                                           │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ [Web ▼] hace [Solicitud recibida ▼]                     │   │
│  │                                                         │   │
│  │ Y además:                                               │   │
│  │ • [método ▼] [es igual a ▼] [agregar_a_lista]           │   │
│  │                                              [🗑️]       │   │
│  │ [+ Agregar condición]                                   │   │
│  │                                                         │   │
│  │ Guardar estos valores:                                  │   │
│  │ • "elProducto" ← [idProducto ▼]                         │   │
│  │ • "elToken"    ← [token ▼]                              │   │
│  │                                              [🗑️]       │   │
│  │ [+ Guardar otro valor]                                  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [+ Agregar otro disparador]                                    │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  ⚡ ENTONCES HACER:                                             │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ [JWT ▼] hace [Verificar ▼]                              │   │
│  │                                                         │   │
│  │ Usando:                                                 │   │
│  │ • token = [elToken ▼]                                   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [+ Agregar otra acción]                                        │
│                                                                 │
│                                        [Cancelar] [✓ Guardar]   │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 8: Plantillas de Conexiones Comunes

```
┌─────────────────────────────────────────────────────────────────┐
│  📋 PLANTILLAS DE CONEXIONES                                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Elige una plantilla para empezar rápido:                       │
│                                                                 │
│  🔐 AUTENTICACIÓN                                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Verificar token antes de acción            [Usar]       │   │
│  │ Responder error si token inválido          [Usar]       │   │
│  │ Crear sesión al iniciar sesión             [Usar]       │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  🗑️ LIMPIEZA EN CASCADA                                         │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Borrar datos del usuario al eliminarlo     [Usar]       │   │
│  │ Borrar comentarios al borrar publicación   [Usar]       │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  🔔 NOTIFICACIONES                                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Notificar cuando baja precio               [Usar]       │   │
│  │ Notificar cuando completa orden            [Usar]       │   │
│  │ Notificar nuevo seguidor                   [Usar]       │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  📤 RESPUESTAS WEB                                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Responder éxito con datos                  [Usar]       │   │
│  │ Responder error con mensaje                [Usar]       │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Al usar una plantilla:**

```
┌─────────────────────────────────────────────────────────────────┐
│  📋 USAR PLANTILLA: Notificar cuando baja precio                │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Esta plantilla necesita:                                       │
│                                                                 │
│  ¿Qué concepto tiene precios?                                   │
│  [Producto ▼]                                                   │
│                                                                 │
│  ¿Dónde guardan los usuarios sus favoritos?                     │
│  [Lista de Deseos ▼]                                            │
│                                                                 │
│  ¿Cómo se llama el campo de precio?                             │
│  [precio ▼]                                                     │
│                                                                 │
│  Mensaje de la notificación:                                    │
│  Título: [¡Bajó de precio!______________]                       │
│  Texto:  [El producto {nombre} ahora cuesta ${precio}]          │
│                                                                 │
│                                           [Cancelar] [✓ Crear]  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 9: Vista de Prueba Rápida

```
┌─────────────────────────────────────────────────────────────────┐
│  🧪 PROBAR MI APLICACIÓN                                        │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué quieres probar?                                           │
│                                                                 │
│  [Web ▼] recibe [Solicitud ▼]                                   │
│                                                                 │
│  Con estos datos:                                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ método:     [agregar_a_lista____]                       │   │
│  │ idProducto: [prod-123___________]                       │   │
│  │ token:      [token-válido-xyz___]                       │   │
│  │                                                         │   │
│  │ [+ Agregar campo]                                       │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [▶ Ejecutar prueba]                                            │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Resultado:**

```
┌─────────────────────────────────────────────────────────────────┐
│  🧪 RESULTADO DE PRUEBA                                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ✅ La prueba funcionó correctamente                            │
│                                                                 │
│  Esto es lo que pasó:                                           │
│                                                                 │
│  1. ✅ Web recibió la solicitud                                 │
│  2. ✅ JWT verificó el token                                    │
│        → Usuario encontrado: "juan@email.com"                   │
│  3. ✅ Lista de Deseos agregó el producto                       │
│        → Producto "prod-123" agregado                           │
│  4. ✅ Web respondió OK                                         │
│        → Código: 200                                            │
│                                                                 │
│  Tiempo total: 45ms                                             │
│                                                                 │
│  [Nueva prueba] [Modificar y repetir] [Ver datos guardados]    │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo 10: Catálogo de Conceptos (Simplificado)

```
┌─────────────────────────────────────────────────────────────────┐
│  📚 AGREGAR FUNCIONALIDAD                                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué necesitas agregar a tu aplicación?                        │
│                                                                 │
│  🔍 [________________________] [Buscar]                         │
│                                                                 │
│  O elige una categoría:                                         │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 👤 Usuarios y Cuentas                                   │   │
│  │    • Registro e inicio de sesión                        │   │
│  │    • Perfiles de usuario                                │   │
│  │    • Roles y permisos                                   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 🛒 Comercio                                             │   │
│  │    • Carrito de compras                                 │   │
│  │    • Lista de deseos                                    │   │
│  │    • Órdenes y pagos                                    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 🔔 Comunicación                                         │   │
│  │    • Notificaciones                                     │   │
│  │    • Correos electrónicos                               │   │
│  │    • Mensajes push                                      │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 📝 Contenido                                            │   │
│  │    • Publicaciones y artículos                          │   │
│  │    • Comentarios                                        │   │
│  │    • Etiquetas y categorías                             │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Al elegir una opción:**

```
┌─────────────────────────────────────────────────────────────────┐
│  🔔 AGREGAR: Notificaciones                                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Esto agregará a tu aplicación:                                 │
│                                                                 │
│  ✓ Concepto "Notificación" con las acciones:                    │
│    • Enviar notificación                                        │
│    • Marcar como leída                                          │
│    • Eliminar notificación                                      │
│                                                                 │
│  ¿Cuándo quieres enviar notificaciones?                         │
│                                                                 │
│  ☑ Cuando se complete una orden                                 │
│  ☑ Cuando baje el precio de un producto en lista de deseos     │
│  ☐ Cuando alguien siga al usuario                               │
│  ☐ Cuando reciba un mensaje                                     │
│                                                                 │
│  [+ Agregar otro caso]                                          │
│                                                                 │
│                                        [Cancelar] [✓ Instalar]  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Resumen de la Experiencia

| Tarea | Antes (DSL directo) | Ahora (Calculadora) |
|-------|---------------------|---------------------|
| Crear concepto | Escribir especificación | Llenar formulario |
| Crear conexión | Escribir código sync | Arrastrar bloques o asistente |
| Depurar | Consultar grafos RDF | Clic en línea de tiempo visual |
| Probar | Escribir datos de prueba | Formulario simple + botón |
| Reutilizar | Copiar/pegar código | Elegir de catálogo con un clic |

**Principios de la calculadora:**

1. **Cero escritura de código** - Todo se hace con clics, selectores y formularios
2. **Asistente paso a paso** - Guía al usuario con preguntas simples
3. **Plantillas listas para usar** - Patrones comunes con un solo clic
4. **Visualización clara** - Flechas y bloques en vez de texto
5. **Pruebas instantáneas** - Probar sin salir de la herramienta


## Análisis: Manejo de Errores en el Paper

Revisando el paper detenidamente, **no existe un mecanismo explícito de acciones compensatorias o rollback**. El modelo funciona de manera diferente:

---

### Cómo maneja errores el paper

**1. Las acciones tienen resultados alternativos (éxito O error):**

```
actions
  register [ user: U ; name: string ; email: string ] 
    => [ user: U ]                    ← resultado exitoso
    
  register [ user: U ; name: string ; email: string ] 
    => [ error: string ]              ← resultado de error
```

**2. Se crean sincronizaciones separadas que reaccionan a cada resultado:**

```
# Sincronización para caso exitoso
sync RegistrationSuccess
when {
  User/register: [] => [ user: ?user ] }   ← éxito
then {
  Profile/create: [ user: ?user ] }

# Sincronización para caso de error  
sync RegistrationError
when {
  User/register: [] => [ error: ?error ] } ← error
then {
  Web/respond: [ error: ?error ; code: 422 ] }
```

**3. El paper recomienda "validar antes de actuar" (no compensar después):**

En la sección 7.4, el LLM identifica un bug donde el usuario se crea antes de validar la contraseña. La solución NO es compensar/borrar el usuario, sino **reordenar** para validar primero:

> "To fix this, we need to validate the password before creating the user."

---

### Lo que falta en mi propuesta de calculadora

Mi diseño no incluyó interfaces para esto. Aquí está cómo debería verse:

---

## Interfaz Corregida: Manejo de Resultados

### Al crear una acción:

```
┌─────────────────────────────────────────────────────────────────┐
│  ⚡ NUEVA ACCIÓN: Agregar producto                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Nombre: [Agregar producto_________]                            │
│                                                                 │
│  Recibe:                                                        │
│  ┌──────────────┬─────────────────┐                            │
│  │ producto     │ [Producto ▼]    │                            │
│  └──────────────┴─────────────────┘                            │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  📗 CUANDO FUNCIONA BIEN:                                       │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  Devuelve:                                                      │
│  ● Confirmación de éxito                                        │
│  ○ Dato específico: [____________]                              │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  📕 POSIBLES ERRORES (definir cada caso):                       │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Error 1: [El producto ya está en la lista_____]         │   │
│  │ Código:  [producto_duplicado__]                         │   │
│  │                                                 [🗑️]    │   │
│  ├─────────────────────────────────────────────────────────┤   │
│  │ Error 2: [La lista está llena_________________]         │   │
│  │ Código:  [lista_llena_________]                         │   │
│  │                                                 [🗑️]    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [+ Agregar otro error posible]                                 │
│                                                                 │
│                                         [Cancelar] [✓ Guardar]  │
└─────────────────────────────────────────────────────────────────┘
```

---

### Al crear una conexión - Elegir a qué resultado reaccionar:

```
┌─────────────────────────────────────────────────────────────────┐
│  🔗 CREAR CONEXIÓN                                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  📥 SE ACTIVA CUANDO:                                           │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  Concepto: [Lista de Deseos ▼]                                  │
│  Acción:   [Agregar producto ▼]                                 │
│                                                                 │
│  ¿Con qué resultado?                                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ○ 📗 Éxito (el producto se agregó correctamente)        │   │
│  │ ● 📕 Error: "El producto ya está en la lista"           │   │
│  │ ○ 📕 Error: "La lista está llena"                        │   │
│  │ ○ 📕 Cualquier error                                     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ═══════════════════════════════════════════════════════════   │
│  ⚡ ENTONCES HACER:                                             │
│  ═══════════════════════════════════════════════════════════   │
│                                                                 │
│  Concepto: [Web ▼]                                              │
│  Acción:   [Responder ▼]                                        │
│                                                                 │
│  Usando:                                                        │
│  ┌────────────────┬─────────────────────────────────┐          │
│  │ código         │ [422_________]                  │          │
│  │ mensaje        │ [Este producto ya está guardado]│          │
│  └────────────────┴─────────────────────────────────┘          │
│                                                                 │
│                                      [Cancelar] [✓ Crear]       │
└─────────────────────────────────────────────────────────────────┘
```

---

### Vista de conexiones por resultado:

```
┌─────────────────────────────────────────────────────────────────┐
│  💝 LISTA DE DESEOS - Conexiones por resultado                  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ⚡ Acción: AGREGAR PRODUCTO                                    │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │  📗 Si ÉXITO:                                           │   │
│  │  ├── Responder OK al usuario               [Editar]     │   │
│  │  └── Enviar notificación de confirmación   [Editar]     │   │
│  │                                                         │   │
│  │  📕 Si ERROR "producto_duplicado":                       │   │
│  │  └── Responder "Ya está en tu lista"       [Editar]     │   │
│  │                                                         │   │
│  │  📕 Si ERROR "lista_llena":                              │   │
│  │  └── Responder "Tu lista está llena"       [Editar]     │   │
│  │                                                         │   │
│  │  ⚠️ Sin conexión para errores no manejados              │   │
│  │     [+ Agregar manejo de error genérico]                │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ⚡ Acción: QUITAR PRODUCTO                                     │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  📗 Si ÉXITO:                                           │   │
│  │  └── Responder OK al usuario               [Editar]     │   │
│  │                                                         │   │
│  │  📕 Si ERROR "no_encontrado":                            │   │
│  │  └── (sin conexión definida)                            │   │
│  │     [+ Agregar manejo]                                  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Asistente: Validar antes de actuar

```
┌─────────────────────────────────────────────────────────────────┐
│  🧙 ASISTENTE: Prevenir errores                                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  💡 Consejo: Es mejor validar ANTES de hacer una acción         │
│     que manejar el error DESPUÉS.                               │
│                                                                 │
│  Tu flujo actual:                                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  1. Solicitud web                                       │   │
│  │       ↓                                                 │   │
│  │  2. Crear usuario          ← puede fallar               │   │
│  │       ↓                                                 │   │
│  │  3. Guardar contraseña     ← puede fallar               │   │
│  │       ↓                                                 │   │
│  │  ❌ Si paso 3 falla, el usuario ya existe (problema)    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  Sugerencia - Validar primero:                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  1. Solicitud web                                       │   │
│  │       ↓                                                 │   │
│  │  2. Validar contraseña     ← solo verifica, no guarda   │   │
│  │       ↓                                                 │   │
│  │  3. Si válida → Crear usuario                           │   │
│  │       ↓                                                 │   │
│  │  4. Guardar contraseña                                  │   │
│  │       ↓                                                 │   │
│  │  ✅ Sin problemas de datos huérfanos                    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [Aplicar sugerencia] [Ignorar]                                 │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Detector de flujos incompletos:

```
┌─────────────────────────────────────────────────────────────────┐
│  ⚠️ REVISIÓN DE FLUJOS                                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Encontré posibles problemas en tus conexiones:                 │
│                                                                 │
│  🔴 ERRORES SIN MANEJAR:                                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ • Lista/Agregar → error "lista_llena"                   │   │
│  │   No hay conexión que responda al usuario               │   │
│  │   [Agregar respuesta de error]                          │   │
│  │                                                         │   │
│  │ • Orden/Crear → error "sin_stock"                       │   │
│  │   No hay conexión que responda al usuario               │   │
│  │   [Agregar respuesta de error]                          │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  🟡 FLUJOS RIESGOSOS (pueden dejar datos huérfanos):            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ • Registro de usuario                                   │   │
│  │   Se crea usuario ANTES de validar contraseña           │   │
│  │   [Ver sugerencia de corrección]                        │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  🟢 FLUJOS CORRECTOS: 15                                        │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Resumen

| Pregunta | Respuesta del Paper |
|----------|---------------------|
| ¿Hay rollback automático? | **No** |
| ¿Hay acciones compensatorias? | **No explícitamente** |
| ¿Cómo se manejan errores? | Como **resultados alternativos** de las acciones |
| ¿Qué hacer cuando algo falla? | Crear **sincronizaciones que reaccionan** al error |
| ¿Mejor práctica? | **Validar antes de actuar** para evitar estados inconsistentes |

La calculadora debe incluir:
1. **Definición de casos de error** al crear acciones
2. **Selector de resultado** (éxito/error) al crear conexiones
3. **Detector de errores sin manejar**
4. **Asistente que sugiera validar primero**

# Dos Piezas Faltantes

---

## Parte 1: Interfaz para Compositor de Soluciones (No Técnico)

Este usuario es alguien de negocio, analista o product manager que arma soluciones usando piezas preconstruidas.

---

### Pantalla principal del Compositor

```
┌─────────────────────────────────────────────────────────────────┐
│  🧩 COMPOSITOR DE SOLUCIONES                                    │
│  Arma tu aplicación sin programar                               │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Qué tipo de aplicación quieres crear?                         │
│                                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐               │
│  │ 🛒          │ │ 📝          │ │ 📅          │               │
│  │ Tienda      │ │ Blog        │ │ Reservas    │               │
│  │ en línea    │ │             │ │             │               │
│  └─────────────┘ └─────────────┘ └─────────────┘               │
│                                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐               │
│  │ 🎓          │ │ 🏥          │ │ ⚙️          │               │
│  │ Cursos      │ │ Citas       │ │ Crear desde │               │
│  │ en línea    │ │ médicas     │ │ cero        │               │
│  └─────────────┘ └─────────────┘ └─────────────┘               │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Selección de capacidades (no conceptos)

```
┌─────────────────────────────────────────────────────────────────┐
│  🛒 TIENDA EN LÍNEA - Elige las capacidades                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ESENCIALES (incluidas):                                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ✅ Registro de usuarios                                 │   │
│  │ ✅ Catálogo de productos                                │   │
│  │ ✅ Carrito de compras                                   │   │
│  │ ✅ Proceso de pago                                      │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  OPCIONALES (elige las que necesites):                          │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │ ☑️ Lista de deseos                                       │   │
│  │    Los clientes pueden guardar productos para después   │   │
│  │                                                         │   │
│  │ ☑️ Reseñas y calificaciones                              │   │
│  │    Los clientes pueden opinar sobre productos           │   │
│  │                                                         │   │
│  │ ☐ Cupones de descuento                                  │   │
│  │    Códigos promocionales para descuentos                │   │
│  │                                                         │   │
│  │ ☑️ Notificaciones                                        │   │
│  │    Avisos por correo o en la app                        │   │
│  │                                                         │   │
│  │ ☐ Programa de puntos                                    │   │
│  │    Acumular puntos por compras                          │   │
│  │                                                         │   │
│  │ ☐ Chat con soporte                                      │   │
│  │    Conversaciones con atención al cliente               │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                          [← Atrás] [Continuar →]│
└─────────────────────────────────────────────────────────────────┘
```

---

### Configurar comportamientos (sin ver sincronizaciones)

```
┌─────────────────────────────────────────────────────────────────┐
│  ⚙️ CONFIGURAR: Notificaciones                                  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Cuándo quieres notificar a tus clientes?                      │
│                                                                 │
│  COMPRAS:                                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ☑️ Cuando su orden es confirmada                         │   │
│  │ ☑️ Cuando su orden es enviada                            │   │
│  │ ☑️ Cuando su orden es entregada                          │   │
│  │ ☐ Recordatorio de carrito abandonado                    │   │
│  │    └─ Después de: [24▼] horas                           │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  LISTA DE DESEOS:                                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ☑️ Cuando un producto baja de precio                     │   │
│  │ ☐ Cuando un producto tiene pocas unidades               │   │
│  │ ☑️ Cuando un producto vuelve a estar disponible          │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  CUENTA:                                                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ☑️ Bienvenida al registrarse                             │   │
│  │ ☐ Felicitación de cumpleaños                            │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                          [← Atrás] [Continuar →]│
└─────────────────────────────────────────────────────────────────┘
```

---

### Configurar reglas de negocio (lenguaje natural)

```
┌─────────────────────────────────────────────────────────────────┐
│  📋 REGLAS DE TU NEGOCIO                                        │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  LISTA DE DESEOS:                                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Máximo de productos por lista: [50____]                 │   │
│  │                                                         │   │
│  │ ¿Qué pasa cuando compran un producto de la lista?       │   │
│  │ ● Quitarlo automáticamente                              │   │
│  │ ○ Dejarlo en la lista                                   │   │
│  │ ○ Preguntar al cliente                                  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  RESEÑAS:                                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ¿Quién puede dejar reseñas?                             │   │
│  │ ○ Cualquier usuario registrado                          │   │
│  │ ● Solo quien haya comprado el producto                  │   │
│  │                                                         │   │
│  │ ¿Moderar reseñas antes de publicar?                     │   │
│  │ ○ Sí, revisar todas                                     │   │
│  │ ● No, publicar automáticamente                          │   │
│  │ ○ Solo si contienen ciertas palabras                    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  CARRITO:                                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ ¿Cuánto tiempo guardar el carrito? [7▼] días            │   │
│  │                                                         │   │
│  │ ¿Reservar inventario al agregar al carrito?             │   │
│  │ ○ Sí                                                    │   │
│  │ ● No, solo al pagar                                     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                          [← Atrás] [Continuar →]│
└─────────────────────────────────────────────────────────────────┘
```

---

### Visualizar flujos (sin código)

```
┌─────────────────────────────────────────────────────────────────┐
│  👁️ ASÍ FUNCIONARÁ TU TIENDA                                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Flujo: CLIENTE COMPRA UN PRODUCTO                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │  😊 Cliente            🏪 Tu tienda                      │   │
│  │     │                      │                            │   │
│  │     │ Agrega al carrito    │                            │   │
│  │     │─────────────────────►│                            │   │
│  │     │                      │                            │   │
│  │     │ Procede a pagar      │                            │   │
│  │     │─────────────────────►│                            │   │
│  │     │                      │                            │   │
│  │     │◄─────────────────────│ Confirma orden             │   │
│  │     │                      │                            │   │
│  │     │◄─────────────────────│ 📧 Email de confirmación   │   │
│  │     │                      │                            │   │
│  │     │                      │ Quita de lista de deseos   │   │
│  │     │                      │ (automático)               │   │
│  │     │                      │                            │   │
│  │     │◄─────────────────────│ 📧 Email cuando se envía   │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [◄ Flujo anterior]              [Flujo siguiente ►]           │
│                                                                 │
│  Otros flujos: Registro │ Lista deseos │ Reseñas │ ...         │
│                                                                 │
│                                          [← Atrás] [Continuar →]│
└─────────────────────────────────────────────────────────────────┘
```

---

### Resumen y generación

```
┌─────────────────────────────────────────────────────────────────┐
│  ✅ TU TIENDA ESTÁ LISTA                                        │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Resumen de tu aplicación:                                      │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 🛒 Tienda en línea                                      │   │
│  │                                                         │   │
│  │ Capacidades incluidas:                                  │   │
│  │ • Registro de usuarios                                  │   │
│  │ • Catálogo de productos                                 │   │
│  │ • Carrito de compras                                    │   │
│  │ • Proceso de pago                                       │   │
│  │ • Lista de deseos                                       │   │
│  │ • Reseñas y calificaciones                              │   │
│  │ • Notificaciones por email                              │   │
│  │                                                         │   │
│  │ 12 flujos de negocio configurados                       │   │
│  │ 8 tipos de notificaciones                               │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ¿Qué quieres hacer ahora?                                      │
│                                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐               │
│  │ 🔍          │ │ 📤          │ │ 🔧          │               │
│  │ Probar      │ │ Exportar    │ │ Enviar a    │               │
│  │ en línea    │ │ para Java   │ │ desarrollo  │               │
│  └─────────────┘ └─────────────┘ └─────────────┘               │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

---

## Parte 2: Transformación del DSL a Backend Java

---

### Pantalla de exportación

```
┌─────────────────────────────────────────────────────────────────┐
│  📤 EXPORTAR A JAVA                                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  CONFIGURACIÓN DEL PROYECTO:                                    │
│                                                                 │
│  Nombre del proyecto:                                           │
│  [mi-tienda-backend________]                                    │
│                                                                 │
│  Paquete base:                                                  │
│  [com.miempresa.tienda_____]                                    │
│                                                                 │
│  Framework:                                                     │
│  ● Spring Boot 3.x                                              │
│  ○ Quarkus                                                      │
│  ○ Micronaut                                                    │
│                                                                 │
│  Base de datos:                                                 │
│  ● PostgreSQL                                                   │
│  ○ MySQL                                                        │
│  ○ MongoDB                                                      │
│                                                                 │
│  ¿Generar también?                                              │
│  ☑️ Documentación de API (OpenAPI/Swagger)                       │
│  ☑️ Pruebas unitarias                                            │
│  ☑️ Docker Compose para desarrollo                               │
│  ☐ Configuración de Kubernetes                                  │
│                                                                 │
│                                      [Cancelar] [📦 Generar]    │
└─────────────────────────────────────────────────────────────────┘
```

---

### Vista previa de lo que se generará

```
┌─────────────────────────────────────────────────────────────────┐
│  📁 ESTRUCTURA DEL PROYECTO                                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  mi-tienda-backend/                                             │
│  ├── 📁 src/main/java/com/miempresa/tienda/                    │
│  │   │                                                         │
│  │   ├── 📁 concepts/          ← Conceptos como servicios      │
│  │   │   ├── 📁 user/                                          │
│  │   │   │   ├── UserConcept.java         (interfaz)           │
│  │   │   │   ├── UserConceptImpl.java     (implementación)     │
│  │   │   │   ├── UserEntity.java          (entidad JPA)        │
│  │   │   │   ├── UserRepository.java      (repositorio)        │
│  │   │   │   └── UserActions.java         (DTOs de acciones)   │
│  │   │   ├── 📁 wishlist/                                      │
│  │   │   ├── 📁 product/                                       │
│  │   │   ├── 📁 cart/                                          │
│  │   │   ├── 📁 order/                                         │
│  │   │   └── 📁 notification/                                  │
│  │   │                                                         │
│  │   ├── 📁 sync/              ← Motor de sincronizaciones     │
│  │   │   ├── SyncEngine.java              (motor principal)    │
│  │   │   ├── SyncRegistry.java            (registro de syncs)  │
│  │   │   ├── ActionRecord.java            (registro acciones)  │
│  │   │   └── FlowContext.java             (contexto de flujo)  │
│  │   │                                                         │
│  │   ├── 📁 syncs/             ← Sincronizaciones generadas    │
│  │   │   ├── RegistrationSyncs.java                            │
│  │   │   ├── WishlistSyncs.java                                │
│  │   │   ├── OrderSyncs.java                                   │
│  │   │   └── NotificationSyncs.java                            │
│  │   │                                                         │
│  │   ├── 📁 web/               ← Concepto Web (bootstrap)      │
│  │   │   ├── WebConcept.java                                   │
│  │   │   └── ApiController.java                                │
│  │   │                                                         │
│  │   └── Application.java                                      │
│  │                                                              │
│  ├── 📁 src/main/resources/                                    │
│  │   ├── application.yml                                       │
│  │   └── openapi.yaml          ← Documentación API             │
│  │                                                              │
│  ├── 📁 src/test/                                              │
│  ├── docker-compose.yml                                        │
│  ├── pom.xml                                                   │
│  └── README.md                                                 │
│                                                                 │
│  [Ver archivo...▼]                       [📥 Descargar ZIP]    │
└─────────────────────────────────────────────────────────────────┘
```

---

### Vista previa de código generado - Concepto

```
┌─────────────────────────────────────────────────────────────────┐
│  📄 WishlistConcept.java                              [Copiar]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  package com.miempresa.tienda.concepts.wishlist;                │
│                                                                 │
│  /**                                                            │
│   * Concepto: Lista de Deseos                                   │
│   * Propósito: Guardar productos para comprar después           │
│   *                                                             │
│   * Generado automáticamente desde DSL                          │
│   */                                                            │
│  public interface WishlistConcept {                             │
│                                                                 │
│      /**                                                        │
│       * Agrega un producto a la lista de deseos                 │
│       * @return ActionResult con éxito o error                  │
│       */                                                        │
│      ActionResult<AddResult> add(AddInput input);               │
│                                                                 │
│      /**                                                        │
│       * Quita un producto de la lista de deseos                 │
│       */                                                        │
│      ActionResult<RemoveResult> remove(RemoveInput input);      │
│                                                                 │
│      /**                                                        │
│       * Vacía toda la lista de deseos                           │
│       */                                                        │
│      ActionResult<ClearResult> clear(ClearInput input);         │
│                                                                 │
│      // DTOs de entrada                                         │
│      record AddInput(                                           │
│          UUID wishlist,                                         │
│          UUID product                                           │
│      ) {}                                                       │
│                                                                 │
│      // DTOs de salida - Éxito                                  │
│      record AddResult(boolean success) {}                       │
│                                                                 │
│      // DTOs de salida - Errores                                │
│      sealed interface AddError {                                │
│          record ProductoDuplicado(String mensaje) implements    │
│              AddError {}                                        │
│          record ListaLlena(String mensaje) implements           │
│              AddError {}                                        │
│      }                                                          │
│  }                                                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Vista previa de código generado - Sincronización

```
┌─────────────────────────────────────────────────────────────────┐
│  📄 WishlistSyncs.java                                [Copiar]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  package com.miempresa.tienda.syncs;                            │
│                                                                 │
│  @Component                                                     │
│  public class WishlistSyncs {                                   │
│                                                                 │
│      private final SyncEngine engine;                           │
│      private final WishlistConcept wishlist;                    │
│      private final JwtConcept jwt;                              │
│                                                                 │
│      @PostConstruct                                             │
│      public void registrarSincronizaciones() {                  │
│                                                                 │
│          // Sync: Agregar a lista cuando usuario lo pide        │
│          engine.registrar(                                      │
│              Sync.nombre("AgregarAListaDeseos")                 │
│                  .cuando(Web.Request.class)                     │
│                      .conDatos(r -> r.metodo().equals(          │
│                          "agregar_a_lista"))                    │
│                  .yTambien(Jwt.Verify.class)                    │
│                      .exitoso()                                 │
│                  .entonces(ctx -> {                             │
│                      var request = ctx.obtener(Web.Request);    │
│                      var usuario = ctx.obtener(Jwt.Verify)      │
│                          .usuario();                            │
│                      var listaId = obtenerListaDeUsuario(       │
│                          usuario);                              │
│                                                                 │
│                      return wishlist.add(new AddInput(          │
│                          listaId,                               │
│                          request.productId()                    │
│                      ));                                        │
│                  })                                             │
│          );                                                     │
│                                                                 │
│          // Sync: Quitar de lista cuando se compra              │
│          engine.registrar(                                      │
│              Sync.nombre("QuitarCompradosDeLista")              │
│                  .cuando(Order.Complete.class)                  │
│                      .exitoso()                                 │
│                  .entonces(ctx -> {                             │
│                      var orden = ctx.obtener(Order.Complete);   │
│                      var lista = obtenerListaDeUsuario(         │
│                          orden.usuario());                      │
│                                                                 │
│                      return wishlist.remove(new RemoveInput(    │
│                          lista,                                 │
│                          orden.producto()                       │
│                      ));                                        │
│                  })                                             │
│          );                                                     │
│      }                                                          │
│  }                                                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Vista previa de código generado - Motor de sincronización

```
┌─────────────────────────────────────────────────────────────────┐
│  📄 SyncEngine.java                                   [Copiar]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  package com.miempresa.tienda.sync;                             │
│                                                                 │
│  @Service                                                       │
│  public class SyncEngine {                                      │
│                                                                 │
│      private final ActionRecordRepository actionRecords;        │
│      private final Map<String, SyncDefinition> syncs;           │
│                                                                 │
│      /**                                                        │
│       * Registra una acción completada y dispara                │
│       * sincronizaciones que esperan este evento                │
│       */                                                        │
│      @Transactional                                             │
│      public void registrarCompletado(                           │
│          String flowToken,                                      │
│          ActionRecord record                                    │
│      ) {                                                        │
│          // Guardar registro de acción                          │
│          actionRecords.save(record.withFlow(flowToken));        │
│                                                                 │
│          // Buscar sincronizaciones que esperan esta acción     │
│          var syncsAplicables = syncs.values().stream()          │
│              .filter(s -> s.esperaAccion(record))               │
│              .filter(s -> !yaEjecutada(flowToken, s, record))   │
│              .toList();                                         │
│                                                                 │
│          // Ejecutar cada sincronización                        │
│          for (var sync : syncsAplicables) {                     │
│              ejecutarSync(flowToken, sync, record);             │
│          }                                                      │
│      }                                                          │
│                                                                 │
│      private void ejecutarSync(                                 │
│          String flowToken,                                      │
│          SyncDefinition sync,                                   │
│          ActionRecord trigger                                   │
│      ) {                                                        │
│          // Verificar cláusula WHERE                            │
│          var bindings = sync.evaluarWhere(trigger);             │
│                                                                 │
│          // Ejecutar cláusula THEN para cada binding            │
│          for (var binding : bindings) {                         │
│              var resultado = sync.ejecutarThen(binding);        │
│              registrarCompletado(flowToken, resultado);         │
│          }                                                      │
│                                                                 │
│          // Marcar como ejecutada (idempotencia)                │
│          marcarEjecutada(flowToken, sync, trigger);             │
│      }                                                          │
│  }                                                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### Integración con proyecto existente

```
┌─────────────────────────────────────────────────────────────────┐
│  🔌 INTEGRAR CON PROYECTO EXISTENTE                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ¿Ya tienes un proyecto Java?                                   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Ruta del proyecto: [/home/dev/mi-proyecto____] [📂]     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  Detección automática:                                          │
│  ✅ Proyecto Maven detectado (pom.xml)                          │
│  ✅ Spring Boot 3.2.1                                           │
│  ✅ Base de datos PostgreSQL configurada                        │
│  ⚠️  Ya existe paquete "com.miempresa.tienda"                   │
│                                                                 │
│  ¿Cómo quieres integrar?                                        │
│                                                                 │
│  ● Agregar como módulo separado                                 │
│    └─ Se crea: /mi-proyecto/concepts-module/                    │
│                                                                 │
│  ○ Agregar al código existente                                  │
│    └─ Se agregan paquetes en src/main/java/                     │
│                                                                 │
│  ○ Solo generar código (copiar manualmente)                     │
│    └─ Se genera ZIP para revisión                               │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  Cambios que se harán:                                          │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 📝 pom.xml                                              │   │
│  │    + Dependencia: concepts-sync-engine:1.0.0            │   │
│  │                                                         │   │
│  │ 📁 Se creará: src/main/java/.../concepts/               │   │
│  │    + 6 conceptos (24 archivos)                          │   │
│  │                                                         │   │
│  │ 📁 Se creará: src/main/java/.../syncs/                  │   │
│  │    + 12 sincronizaciones (4 archivos)                   │   │
│  │                                                         │   │
│  │ 📝 application.yml                                      │   │
│  │    + Configuración del motor de sincronización          │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  [Ver cambios detallados]         [Cancelar] [✓ Aplicar]       │
└─────────────────────────────────────────────────────────────────┘
```

---

### Mapeo de conceptos a entidades existentes

```
┌─────────────────────────────────────────────────────────────────┐
│  🔄 MAPEAR A CÓDIGO EXISTENTE                                   │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Encontré entidades similares en tu proyecto.                   │
│  ¿Quieres reutilizarlas?                                        │
│                                                                 │
│  CONCEPTO                    TU CÓDIGO EXISTENTE                │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │  👤 User        →    [Usuario.java        ▼]            │   │
│  │                      ✅ Campos compatibles              │   │
│  │                                                         │   │
│  │  📦 Product     →    [Producto.java       ▼]            │   │
│  │                      ✅ Campos compatibles              │   │
│  │                                                         │   │
│  │  🛒 Cart        →    [CarritoCompras.java ▼]            │   │
│  │                      ⚠️ Falta campo "expiraEn"          │   │
│  │                      [Ver sugerencia de migración]      │   │
│  │                                                         │   │
│  │  💝 Wishlist    →    [Crear nueva         ▼]            │   │
│  │                      (no existe equivalente)            │   │
│  │                                                         │   │
│  │  📋 Order       →    [Pedido.java         ▼]            │   │
│  │                      ✅ Campos compatibles              │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                                      [Cancelar] [✓ Continuar]  │
└─────────────────────────────────────────────────────────────────┘
```

---

### Verificación post-integración

```
┌─────────────────────────────────────────────────────────────────┐
│  ✅ INTEGRACIÓN COMPLETADA                                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Se han generado e integrado:                                   │
│                                                                 │
│  ✅ 6 conceptos                                                 │
│  ✅ 12 sincronizaciones                                         │
│  ✅ Motor de sincronización                                     │
│  ✅ Pruebas unitarias (47 tests)                                │
│  ✅ Documentación OpenAPI                                       │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  Próximos pasos:                                                │
│                                                                 │
│  1. Ejecutar migraciones de base de datos:                      │
│     ┌──────────────────────────────────────────────────────┐   │
│     │ $ mvn flyway:migrate   # o usar comando de liquibase │   │
│     └──────────────────────────────────────────────────────┘   │
│                                                                 │
│  2. Ejecutar pruebas:                                           │
│     ┌──────────────────────────────────────────────────────┐   │
│     │ $ mvn test                                           │   │
│     └──────────────────────────────────────────────────────┘   │
│                                                                 │
│  3. Iniciar aplicación:                                         │
│     ┌──────────────────────────────────────────────────────┐   │
│     │ $ mvn spring-boot:run                                │   │
│     └──────────────────────────────────────────────────────┘   │
│                                                                 │
│  4. Ver documentación API:                                      │
│     http://localhost:8080/swagger-ui                            │
│                                                                 │
│  [Abrir en IDE] [Ver documentación] [Cerrar]                   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Resumen de los 3 Roles

| Rol | Qué hace | Qué ve |
|-----|----------|--------|
| **Arquitecto** | Define conceptos y acciones | DSL de especificación, diagramas técnicos |
| **Desarrollador** | Crea sincronizaciones, depura | Calculadora visual, código generado |
| **Compositor (negocio)** | Arma soluciones, configura reglas | Capacidades, flujos de negocio, checkboxes |

---

## Flujo Completo de Transformación

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  Compositor  │     │ Calculadora  │     │   Proyecto   │
│  (negocio)   │     │   (visual)   │     │    Java      │
└──────┬───────┘     └──────┬───────┘     └──────┬───────┘
       │                    │                    │
       │ Elige capacidades  │                    │
       │ Configura reglas   │                    │
       ▼                    │                    │
┌──────────────┐           │                    │
│ Configuración│           │                    │
│ de negocio   │───────────►                    │
└──────────────┘           │                    │
                           │ Genera             │
                           │ conceptos y        │
                           │ sincronizaciones   │
                           ▼                    │
                    ┌──────────────┐           │
                    │     DSL      │           │
                    │  (interno)   │───────────►
                    └──────────────┘           │
                                               │ Transpila a
                                               │ código Java
                                               ▼
                                        ┌──────────────┐
                                        │   Código     │
                                        │   Java       │
                                        │  ejecutable  │
                                        └──────────────┘
```

El compositor nunca ve el DSL. El desarrollador puede verlo opcionalmente. El código Java es el producto final que se ejecuta.

Para manejar los permisos de manera efectiva en esta herramienta ("Mycelium"), no basta con simplemente bloquear botones. La interfaz debe **adaptarse completamente** al modelo mental de cada usuario.

Aquí te presento cómo se gestiona el control de acceso y cómo cambia la experiencia según el rol.

---

## 1. Pantalla de Gestión de Equipo (Vista de Administrador)

Aquí es donde se asignan los roles a los usuarios dentro de un proyecto.

```
┌─────────────────────────────────────────────────────────────────┐
│  👥 GESTIÓN DE EQUIPO - Proyecto: E-commerce V1                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  USUARIOS Y ROLES:                                              │
│                                                                 │
│  ┌──────────────────┬─────────────────┬─────────────────────┐  │
│  │ Usuario          │ Rol Principal   │ Permisos Adicionales│  │
│  ├──────────────────┼─────────────────┼─────────────────────┤  │
│  │ 👩‍💻 Ana (CTO)     │ 🏛️ Arquitecto   │ [👑 Admin Total]    │  │
│  │ 👨‍💻 Carlos (Dev)  │ 🛠️ Desarrollad. │ [✅ Ver Costos]     │  │
│  │ 👔 Luis (PM)     │ 🧩 Compositor   │ [❌ Ver Código]     │  │
│  │ 👩‍💼 Sofía (Biz)   │ 🧩 Compositor   │ [❌ Ver Código]     │  │
│  └──────────────────┴─────────────────┴─────────────────────┘  │
│                                                                 │
│  DEFINICIÓN DE ROLES:                                           │
│                                                                 │
│  🏛️ ARQUITECTO                                                  │
│     Puede: Crear Conceptos, Definir Estructuras de Datos,       │
│            Configurar Generadores de Código.                    │
│     No puede: (Sin restricciones)                               │
│                                                                 │
│  🛠️ DESARROLLADOR                                               │
│     Puede: Crear Sincronizaciones, Usar Depurador, Exportar.    │
│     No puede: Modificar Conceptos Core (Solo lectura).          │
│                                                                 │
│  🧩 COMPOSITOR (NEGOCIO)                                        │
│     Puede: Usar Catálogo, Configurar Reglas, Ver Flujos.        │
│     No puede: Ver DSL, Ver Sincronizaciones, Ver Código.        │
│                                                                 │
│  [+ Invitar Usuario]                      [Guardar Cambios]     │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. Cómo cambia el Menú Principal según el Rol

La clave no es mostrar un error de "Acceso Denegado", sino **ocultar la complejidad** que no le corresponde a cada rol.

### A. Vista del Compositor (Negocio)
*Enfoque: Capacidades, Reglas y Resultados.*

```
┌─────────────────────────────────────────────────────────────────┐
│  🧩 Mycelium | Hola, Luis                                 │
├─────────────────────────────────────────────────────────────────┤
│  MENU:                                                          │
│                                                                 │
│  🏠 Inicio            ┌──────────────────────────────────────┐  │
│  📚 Catálogo          │  TU APLICACIÓN: Tienda V1            │  │
│  ⚙️ Reglas de Negocio │                                      │  │
│  👁️ Flujos Visuales   │  Estado: Lista para desarrollo       │  │
│  📤 Exportar Doc      │  Capacidades: 12                     │  │
│                       └──────────────────────────────────────┘  │
│                                                                 │
│  (Oculto: Editor DSL, Sincronizaciones, Depurador Técnico)      │
└─────────────────────────────────────────────────────────────────┘
```

### B. Vista del Desarrollador
*Enfoque: Lógica, Conexiones y Debugging.*

```
┌─────────────────────────────────────────────────────────────────┐
│  🛠️ Mycelium | Hola, Carlos                               │
├─────────────────────────────────────────────────────────────────┤
│  MENU:                                                          │
│                                                                 │
│  🏠 Inicio            ┌──────────────────────────────────────┐  │
│  📦 Mis Conceptos     │  ÚLTIMA ACTIVIDAD                    │  │
│  🔗 Sincronizaciones  │                                      │  │
│  🔍 Depurador         │  🐛 Bug en "Pago Rechazado"          │  │
│  🧪 Pruebas           │  ✅ Test "Wishlist" pasó             │  │
│  📤 Generar Código    └──────────────────────────────────────┘  │
│                                                                 │
│  (Oculto: Edición profunda de Conceptos Core - Solo Lectura)    │
└─────────────────────────────────────────────────────────────────┘
```

### C. Vista del Arquitecto
*Enfoque: Estructura, Definición y Gobierno.*

```
┌─────────────────────────────────────────────────────────────────┐
│  🏛️ Mycelium | Hola, Ana                                  │
├─────────────────────────────────────────────────────────────────┤
│  MENU:                                                          │
│                                                                 │
│  🏠 Inicio            ┌──────────────────────────────────────┐  │
│  📐 Definir Conceptos │  GOBIERNO DEL SISTEMA                │  │
│  🔗 Sincronizaciones  │                                      │  │
│  👥 Gestión Equipo    │  ⚠️ 3 Conceptos sin documentación    │  │
│  ⚙️ Config. Backend   │  📦 Versión del Core: 2.1.0          │  │
│  📝 Editor DSL Puro   └──────────────────────────────────────┘  │
│                                                                 │
│  (Tiene acceso a todo)                                          │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. Comportamiento en Pantallas Compartidas

A veces, diferentes roles ven la misma pantalla pero con diferentes niveles de interacción.

### Ejemplo: Pantalla de un Concepto "Producto"

**Lo que ve el Compositor (Negocio):**
```
┌──────────────────────────────────────────────────┐
│ 📦 Producto                                      │
│                                                  │
│ Descripción: Artículo vendible en la tienda.     │
│                                                  │
│ Campos visibles: Nombre, Precio, Foto.           │
│                                                  │
│ [Editar Descripción]  (Solo texto y ayuda)       │
└──────────────────────────────────────────────────┘
```

**Lo que ve el Desarrollador (Técnico):**
```
┌──────────────────────────────────────────────────┐
│ 📦 Producto                                      │
│                                                  │
│ State:                                           │
│ - name: string                                   │
│ - price: Money                                   │
│                                                  │
│ Actions: create, updatePrice, delete             │
│                                                  │
│ ⚠️ Modo Lectura: Contacta al Arquitecto para     │
│    cambiar la estructura de datos.               │
└──────────────────────────────────────────────────┘
```

**Lo que ve el Arquitecto (Admin):**
```
┌──────────────────────────────────────────────────┐
│ 📦 Producto                    [Modo Edición ✏️] │
│                                                  │
│ State Definition (DSL):                          │
│   products: set P                                │
│   price: P -> Money                              │
│                                                  │
│ [Modificar Estructura] [Borrar Concepto]         │
└──────────────────────────────────────────────────┘
```

---

## 4. Matriz de Permisos (Lógica Interna)

El sistema valida cada acción contra esta tabla:

| Funcionalidad | 🧩 Compositor | 🛠️ Desarrollador | 🏛️ Arquitecto |
| :--- | :---: | :---: | :---: |
| **Conceptos** |
| Ver Lista | ✅ | ✅ | ✅ |
| Ver Detalles Técnicos | ❌ | ✅ | ✅ |
| Crear/Editar/Borrar | ❌ | 🔒 (Solo lectura) | ✅ |
| **Sincronizaciones** |
| Ver Flujos Visuales | ✅ (Alto nivel) | ✅ (Detallado) | ✅ |
| Crear/Editar Conexión | ❌ | ✅ | ✅ |
| Ver Código Generado | ❌ | ✅ | ✅ |
| **Configuración** |
| Reglas de Negocio | ✅ | ✅ | ✅ |
| Configuración Java/DB | ❌ | ✅ | ✅ |
| Gestión de Usuarios | ❌ | ❌ | ✅ |

---

## 5. Manejo de Conflictos y "Solicitudes de Cambio"

¿Qué pasa si un Desarrollador necesita cambiar un Concepto pero no tiene permiso? El sistema implementa un flujo de solicitud.

**Pantalla del Desarrollador:**
```
┌─────────────────────────────────────────────────────────────────┐
│  🚫 ACCESO RESTRINGIDO                                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  No tienes permiso para modificar la estructura de "Usuario".   │
│  Esto es responsabilidad del Arquitecto.                        │
│                                                                 │
│  ¿Qué necesitas cambiar?                                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Necesito agregar un campo "fechaNacimiento" para la     │   │
│  │ promoción de cumpleaños.                                │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│                     [Cancelar] [📨 Enviar Solicitud a Ana]      │
└─────────────────────────────────────────────────────────────────┘
```

**Notificación al Arquitecto:**
```
┌─────────────────────────────────────────────────────────────────┐
│  🔔 NUEVA SOLICITUD                                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Carlos solicita un cambio en Concepto: Usuario                 │
│  "Necesito agregar un campo fechaNacimiento..."                 │
│                                                                 │
│  [Rechazar] [⚡ Aprobar y Aplicar] [Abrir Editor]               │
└─────────────────────────────────────────────────────────────────┘
```

Esto mantiene la integridad del diseño arquitectónico mientras permite la colaboración fluida.

Para que **Mycelium** sea robusto y profesional, no debe inventar su propio sistema de guardado, sino actuar como una **interfaz gráfica sobre Git**.

Sin embargo, la forma en que cada rol interactúa con Git es radicalmente distinta. La aplicación actúa como una "máscara" que traduce acciones de usuario a comandos de Git.

Aquí te explico la estrategia de gestión de versiones:

---

## 1. Estructura del Repositorio (Lo que se guarda)

Aunque el usuario ve "cajas y flechas", lo que se guarda en Git es texto plano (el DSL).

```text
/mi-proyecto-repo
├── .git/
├── studio.config.json       ← Configuración visual (colores, posiciones de nodos)
├── src/
│   ├── dsl/
│   │   ├── concepts/
│   │   │   ├── wishlist.cpt
│   │   │   └── user.cpt
│   │   └── syncs/
│   │       ├── wishlist_syncs.sync
│   │       └── auth_flow.sync
│   └── java-config/         ← Configuración del generador (package name, DB)
└── README.md
```

*Nota: El código Java generado NO se suele guardar aquí (o se guarda en una carpeta `generated/`), ya que es un "artefacto" derivado del DSL.*

---

## 2. Abstracción por Rol (La "Máscara")

La aplicación traduce la complejidad de Git según el usuario:

### A. Para el Compositor (Negocio)
**Metáfora:** "Borradores y Publicaciones" (Como un CMS tipo WordPress).

| Acción en UI | Comando Git Ejecutado (Invisible) |
| :--- | :--- |
| **"Empezar a editar"** | `git checkout -b feature/draft-luis-wishlist` |
| **"Guardar cambio"** | `git commit -am "Update via Studio: Wishlist rules"` |
| **"Deshacer"** | `git reset --hard HEAD~1` |
| **"Solicitar Publicación"**| `git push` + Crear **Pull Request** automático |

### B. Para el Desarrollador
**Metáfora:** "Git Completo con Ayudas".

| Acción en UI | Comando Git Ejecutado |
| :--- | :--- |
| **"Crear Rama"** | `git branch` (interfaz visual) |
| **"Sincronizar"** | `git pull --rebase` |
| **"Resolver Conflicto"**| UI visual de Merge de 3 vías |
| **"Generar Código"** | Ejecución de script local de compilación |

---

## 3. Flujo de Trabajo: "El Ciclo de Vida de un Cambio"

Imaginemos que Luis (Compositor) quiere cambiar una regla de negocio y Carlos (Dev) debe aprobarla.

### Paso 1: El Espacio de Trabajo (Branching)
Cuando Luis entra a la aplicación, no edita la versión "en vivo" (Main).
*   La App crea automáticamente una rama aislada (Sandbox).
*   **UI:** "Estás editando en modo: **Borrador Personal**".

### Paso 2: Guardado Automático (Commits)
Cada vez que Luis hace un cambio significativo (ej. marca un checkbox de notificación), la App hace un commit en su rama.
*   **Mensaje automático:** "UI: Activada notificación de precio bajo".

### Paso 3: La Solicitud de Aprobación (Pull Request)
Luis termina y pulsa el botón **"Enviar cambios a revisión"**.
1.  La App hace `git push`.
2.  La App usa la API de GitHub/GitLab para abrir una **Pull Request**.
3.  **UI:** "Tus cambios están esperando aprobación de un técnico".

### Paso 4: Revisión del Desarrollador (Code Review Visual)
Carlos recibe una notificación. Abre Mycelium en la sección "Revisiones".

**Pantalla de Diff Visual:**
```
┌─────────────────────────────────────────────────────────────────┐
│  🔍 REVISIÓN DE CAMBIOS (Pull Request #42)                      │
├─────────────────────────────────────────────────────────────────┤
│  Solicitado por: Luis (PM)                                      │
│  Cambio: Reglas de Wishlist                                     │
│                                                                 │
│  ┌───────────────────────┐       ┌───────────────────────┐      │
│  │ VERSIÓN ACTUAL (Main) │       │ PROPUESTA (Luis)      │      │
│  ├───────────────────────┤       ├───────────────────────┤      │
│  │ Max Items: 50         │       │ Max Items: 100   ✨   │      │
│  │ Notificar: No         │       │ Notificar: Sí    ✨   │      │
│  └───────────────────────┘       └───────────────────────┘      │
│                                                                 │
│  🔍 Ver impacto en código generado:                             │
│     El cambio en "Notificar" generará una nueva                 │
│     Sincronización `NotifyPriceDrop.java`.                      │
│                                                                 │
│  [💬 Comentar]    [❌ Rechazar]    [✅ Aprobar y Fusionar]      │
└─────────────────────────────────────────────────────────────────┘
```

Si Carlos aprueba, la App ejecuta el **Merge** a la rama `main`.

---

## 4. Manejo de Conflictos (Visual Merging)

Si dos personas editan el mismo concepto al mismo tiempo, Git reportará un conflicto en el archivo `.cpt`. La aplicación **no** debe mostrar marcadores de conflicto de texto (`<<<<<<< HEAD`).

**Pantalla de Resolución de Conflictos:**

```
┌─────────────────────────────────────────────────────────────────┐
│  ⚔️ CONFLICTO DETECTADO: Concepto "Usuario"                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Ana cambió el campo "Email":   Luis cambió el campo "Email":   │
│  ┌──────────────────────────┐   ┌──────────────────────────┐    │
│  │ Tipo: String             │   │ Tipo: EmailAddress       │    │
│  │ Único: Sí                │   │ Único: No                │    │
│  └──────────────────────────┘   └──────────────────────────┘    │
│                                                                 │
│  ¿Qué versión deseas conservar?                                 │
│                                                                 │
│  [Usar la de Ana]    [Usar la de Luis]    [Combinar Manualmente]│
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

El "Combinar Manualmente" regenera el archivo DSL combinando las líneas seleccionadas sin que el usuario toque código.

---

## 5. Integración CI/CD (La Transformación Final)

Una vez que el cambio llega a la rama `main`, entra en acción el pipeline de DevOps (GitHub Actions, Jenkins, etc.), que es externo a la aplicación pero orquestado por ella.

1.  **Git Push a Main:** La App confirma el merge.
2.  **Webhook:** Git avisa al servidor de CI.
3.  **Compilación DSL:** El servidor ejecuta el "Transpilador" (la lógica del paper).
4.  **Generación Java:** Se crean los archivos `.java`.
5.  **Tests:** Se ejecutan los tests generados automáticamente.
6.  **Despliegue:** Si todo pasa, se actualiza el backend Java en el servidor de desarrollo/producción.

**Feedback en la App:**
```
┌─────────────────────────────────────────────────────────────────┐
│  🚀 ESTADO DEL DESPLIEGUE                                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  1. Guardado en Git .......... ✅ Completado                    │
│  2. Generando Java ........... ✅ Completado (2s)               │
│  3. Ejecutando Pruebas ....... ⏳ En progreso (45%)             │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Resumen de la Gestión Git

1.  **Fuente de la Verdad:** Archivos DSL (`.cpt`, `.sync`) almacenados en el repo, sincronizaciones y conceptos previamente creados.
2.  **Transparencia:**
    *   **Negocio:** Ve "Versiones" y "Solicitudes de cambio".
    *   **Técnico:** Ve "Branches", "Commits" y "PRs".
3.  **Conflictos:** Se resuelven comparando objetos visuales, no líneas de texto.
4.  **Java:** Es un resultado desechable y regenerable del proceso de construcción (Build Artifact).