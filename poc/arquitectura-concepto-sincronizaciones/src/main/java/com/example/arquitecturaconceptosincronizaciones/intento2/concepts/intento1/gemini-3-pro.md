El artículo "What You See Is What It Does" (WYSIWID) propone una arquitectura donde el software se divide en dos componentes principales:

1.  **Conceptos:** Servicios independientes que gestionan su propio estado y no saben nada unos de otros.
2.  **Sincronizaciones (Syncs):** Reglas que escuchan acciones de un concepto y disparan acciones en otro.

Para llevar esto a la práctica en **Java**, no necesitamos el lenguaje específico del paper (basado en RDF/SPARQL), pero sí necesitamos emular su estructura: **desacoplamiento total** y un **mediador de eventos centralizado**.

Aquí tienes una implementación completa y funcional en Java puro que simula este patrón utilizando el ejemplo de `User` (Usuario) y `Password` (Contraseña) del paper.

### 1. Definición de la Infraestructura (El Motor)

Primero, necesitamos definir qué es una "Acción" y crear el "Motor de Sincronización" que actúa como el pegamento del sistema.

```java
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

// 1. La Acción: Representa tanto la entrada (input) como la salida (output)
// Es inmutable y puramente datos.
record ActionInput(String concept, String actionName, Map<String, Object> args) {}
record ActionOutput(Map<String, Object> data, String error) {
    public boolean isSuccess() { return error == null; }
}

// Evento completo que ocurrió en el sistema (para el historial/traza)
record ActionEvent(ActionInput input, ActionOutput output) {}

// 2. Interfaz de Concepto
// Un concepto es una caja negra que recibe inputs y devuelve outputs.
interface Concept {
    String getName();
    ActionOutput execute(String actionName, Map<String, Object> args);
}

// 3. Regla de Sincronización
// "Cuando pase X (predicate), haz Y (consumer)"
record SyncRule(String name, Predicate<ActionEvent> when, Consumer<ActionEvent> then) {}

// 4. El Motor de Sincronización (The Engine)
// Orquesta todo. Los conceptos no se llaman entre sí, el motor lo hace.
class SyncEngine {
    private final Map<String, Concept> concepts = new HashMap<>();
    private final List<SyncRule> syncRules = new ArrayList<>();
    // Historial de acciones (Provenance/Transparencia)
    private final List<ActionEvent> actionLog = new ArrayList<>();

    public void registerConcept(Concept c) {
        concepts.put(c.getName(), c);
    }

    public void registerSync(String name, Predicate<ActionEvent> when, Consumer<ActionEvent> then) {
        syncRules.add(new SyncRule(name, when, then));
    }

    // Método principal para ejecutar una acción
    public void dispatch(String conceptName, String actionName, Map<String, Object> args) {
        Concept concept = concepts.get(conceptName);
        if (concept == null) throw new IllegalArgumentException("Concepto desconocido: " + conceptName);

        System.out.println(">>> Ejecutando: " + conceptName + "/" + actionName + " " + args);

        // 1. Ejecutar la acción en el concepto
        ActionInput input = new ActionInput(conceptName, actionName, args);
        ActionOutput output = concept.execute(actionName, args);
        
        // 2. Registrar el evento
        ActionEvent event = new ActionEvent(input, output);
        actionLog.add(event);

        if (output.isSuccess()) {
            System.out.println("    ✅ Resultado: " + output.data());
        } else {
            System.out.println("    ❌ Error: " + output.error());
        }

        // 3. Evaluar Sincronizaciones (Efectos secundarios)
        // Si una regla hace match, ejecuta su lógica (que suele ser otro dispatch)
        for (SyncRule rule : syncRules) {
            if (rule.when().test(event)) {
                System.out.println("    ⚡ Sync disparado: " + rule.name());
                rule.then().accept(event);
            }
        }
    }
}
```

### 2. Implementación de los Conceptos

Observa que `UserConcept` no tiene ni idea de que existe `PasswordConcept`. Solo se preocupan de su propio estado.

```java
// Concepto: User
// Propósito: Gestionar identidad básica (nombre, email, id)
class UserConcept implements Concept {
    // Estado interno (simulando base de datos)
    private Map<String, Map<String, Object>> users = new HashMap<>();

    @Override
    public String getName() { return "User"; }

    @Override
    public ActionOutput execute(String action, Map<String, Object> args) {
        if ("register".equals(action)) {
            String username = (String) args.get("username");
            String email = (String) args.get("email");
            
            // Simular validación
            if (users.values().stream().anyMatch(u -> u.get("email").equals(email))) {
                return new ActionOutput(null, "Email ya existe");
            }

            String userId = UUID.randomUUID().toString();
            Map<String, Object> newUser = Map.of("id", userId, "username", username, "email", email);
            users.put(userId, newUser);

            // Retornamos solo lo relevante del concepto User
            return new ActionOutput(Map.of("userId", userId), null);
        }
        return new ActionOutput(null, "Acción desconocida");
    }
}

// Concepto: Password
// Propósito: Gestionar credenciales
class PasswordConcept implements Concept {
    private Map<String, String> passwords = new HashMap<>();

    @Override
    public String getName() { return "Password"; }

    @Override
    public ActionOutput execute(String action, Map<String, Object> args) {
        if ("set".equals(action)) {
            String userId = (String) args.get("userId");
            String password = (String) args.get("password");

            // Lógica interna (hash, salt, etc.)
            passwords.put(userId, "hashed_" + password);
            
            return new ActionOutput(Map.of("status", "set_success"), null);
        }
        return new ActionOutput(null, "Acción desconocida");
    }
}
```

### 3. La Práctica: Uniendo todo con Sincronizaciones

Aquí es donde ocurre la magia del paper. En lugar de un controlador gigante ("Spaghetti Code"), definimos reglas granulares.

Imaginemos un flujo de registro: El usuario envía una petición con *Username*, *Email* y *Password*.
1. El concepto `User` registra el usuario.
2. Una **Sincronización** detecta ese éxito y llama al concepto `Password` para guardar la contraseña.

```java
public class WYSIWIDExample {
    public static void main(String[] args) {
        // 1. Inicializar Motor y Conceptos
        SyncEngine engine = new SyncEngine();
        engine.registerConcept(new UserConcept());
        engine.registerConcept(new PasswordConcept());

        // 2. Definir Sincronizaciones (La lógica de negocio)
        
        /* 
           SYNC: SetPasswordOnRegister
           WHEN: User/register se completa exitosamente
           THEN: Invocar Password/set usando el ID generado y la password original
        */
        engine.registerSync(
            "SetPasswordOnRegister",
            // WHEN clause
            (event) -> event.input().concept().equals("User") 
                    && event.input().actionName().equals("register")
                    && event.output().isSuccess(),
            
            // THEN clause
            (event) -> {
                // Extraemos datos del evento anterior
                String newUserId = (String) event.output().data().get("userId");
                // Nota: En una app real, el password vendría del contexto de la petición original.
                // Aquí lo tomamos de los argumentos originales por simplicidad.
                String passwordRaw = (String) event.input().args().get("password");

                // Disparamos la siguiente acción
                engine.dispatch("Password", "set", Map.of(
                    "userId", newUserId,
                    "password", passwordRaw
                ));
            }
        );

        // SYNC: Bienvenida (Ejemplo de notificación)
        engine.registerSync(
            "SendWelcomeEmail",
            (event) -> event.input().concept().equals("User") 
                    && event.input().actionName().equals("register")
                    && event.output().isSuccess(),
            (event) -> {
                System.out.println("    📧 [Sistema de Correo] Enviando bienvenida a " + event.input().args().get("email"));
            }
        );

        // 3. Simular una petición externa (El "Web Request" del paper)
        System.out.println("--- Inicio del Flujo de Registro ---");
        
        Map<String, Object> requestPayload = Map.of(
            "username", "eagon_m",
            "email", "eagon@mit.edu",
            "password", "secret123" 
            // Nota: 'password' se pasa a User/register aunque User no lo use, 
            // para que esté disponible en el evento para la sincronización.
        );

        engine.dispatch("User", "register", requestPayload);
    }
}
```

### ¿Por qué esto cumple con el patrón WYSIWID?

1.  **Legibilidad (Legibility):** Si miras el bloque `main`, puedes ver explícitamente las reglas de negocio (`SetPasswordOnRegister`). No están escondidas dentro de la clase `UserConcept`. Lo que ves en las reglas es lo que el sistema hace.
2.  **Modularidad:** Si borras `PasswordConcept`, `UserConcept` sigue funcionando perfectamente para crear usuarios (aunque no tengan password). No hay `import PasswordService` dentro de `UserService`.
3.  **Integridad y Trazabilidad:** El `SyncEngine` guarda un log (`actionLog`). Si algo falla, puedes reproducir exactamente qué evento disparó qué sincronización, cumpliendo con la "transparencia" que menciona el paper.
4.  **Granularidad:** Podemos añadir una nueva regla (ej. `CreateProfileOnRegister`) sin tocar el código existente de `User` ni de `Password`.

### Diferencias Clave con la Programación Tradicional

*   **Tradicional (Servicios):** `UserService.register()` llamaría a `PasswordService.setPassword()`. Esto crea acoplamiento.
*   **WYSIWID:** `UserConcept` termina su trabajo y emite un evento (Action Output). El `SyncEngine` observa ese evento y decide qué hacer después basándose en reglas declarativas.