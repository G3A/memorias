# Implementación de Conceptos y Sincronizaciones en Java/Spring Boot

Te presento un ejemplo basado en el flujo de **registro de usuario con validación de password** del paper, que ilustra el problema de compensación (validar ANTES de crear).

## Estructura del Proyecto (Vertical Slice por Concepto)

```
src/
├── main/java/com/example/conceptos/
│   ├── nucleo/                          # 🏗️ Framework (Arquitecto)
│   │   ├── concepto/
│   │   │   ├── Concepto.java
│   │   │   ├── Accion.java
│   │   │   └── ResultadoAccion.java
│   │   ├── sincronizacion/
│   │   │   ├── MotorSincronizacion.java
│   │   │   ├── Sincronizacion.java
│   │   │   ├── ClausulaWhen.java
│   │   │   └── RegistroAccion.java
│   │   └── flujo/
│   │       └── TokenFlujo.java
│   │
│   ├── conceptos/                       # 📦 Conceptos (IA + Dev)
│   │   ├── usuario/
│   │   │   ├── Usuario.java             # Entidad
│   │   │   ├── UsuarioConcepto.java     # Definición DSL
│   │   │   ├── UsuarioAcciones.java     # Funciones puras
│   │   │   ├── UsuarioRepositorio.java  # Borde IO
│   │   │   └── UsuarioAdaptador.java    # Adaptador JPA
│   │   ├── password/
│   │   │   ├── PasswordConcepto.java
│   │   │   ├── PasswordAcciones.java
│   │   │   └── PasswordRepositorio.java
│   │   ├── perfil/
│   │   │   └── ...
│   │   └── web/
│   │       └── WebConcepto.java         # Bootstrap
│   │
│   ├── sincronizaciones/                # 🔗 Syncs (IA + Dev)
│   │   └── RegistroSincronizaciones.java
│   │
│   └── aplicacion/
│       ├── ConceptosApplication.java
│       └── configuracion/
│
└── test/java/com/example/conceptos/
    ├── unitarias/
    │   ├── PasswordAccionesTest.java
    │   └── UsuarioAccionesTest.java
    └── integracion/
        └── RegistroFlujoTest.java
```

---

## 1. Núcleo del Framework (Lo que construye el Arquitecto)

### 1.1 DSL Base para Conceptos

```java
// nucleo/concepto/Concepto.java
package com.example.conceptos.nucleo.concepto;

import java.lang.annotation.*;

/**
 * Marca una clase como un Concepto.
 * 
 * 🏗️ ARQUITECTO: Define esta anotación.
 * 🤖 IA: La usa al generar conceptos desde especificaciones.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Concepto {
    String nombre();
    String proposito();
    String version() default "1.0";
}
```

```java
// nucleo/concepto/Accion.java
package com.example.conceptos.nucleo.concepto;

import java.lang.annotation.*;

/**
 * Marca un método como una Acción de concepto.
 * Las acciones son funciones puras: entrada -> salida.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Accion {
    String nombre();
    String descripcion() default "";
}
```

```java
// nucleo/concepto/ResultadoAccion.java
package com.example.conceptos.nucleo.concepto;

import java.util.*;

/**
 * Resultado de una acción: éxito con valor O error.
 * Nunca ambos. Inmutable.
 * 
 * 🏗️ ARQUITECTO: Provee este tipo sellado.
 */
public sealed interface ResultadoAccion<T> {
    
    record Exito<T>(T valor, Map<String, Object> metadata) implements ResultadoAccion<T> {
        public Exito(T valor) {
            this(valor, Map.of());
        }
    }
    
    record Error<T>(String codigo, String mensaje, Map<String, Object> detalles) implements ResultadoAccion<T> {
        public Error(String codigo, String mensaje) {
            this(codigo, mensaje, Map.of());
        }
    }
    
    // Métodos de fábrica
    static <T> ResultadoAccion<T> exito(T valor) {
        return new Exito<>(valor);
    }
    
    static <T> ResultadoAccion<T> exito(T valor, Map<String, Object> metadata) {
        return new Exito<>(valor, metadata);
    }
    
    static <T> ResultadoAccion<T> error(String codigo, String mensaje) {
        return new Error<>(codigo, mensaje);
    }
    
    // Utilidades
    default boolean esExito() {
        return this instanceof Exito;
    }
    
    default boolean esError() {
        return this instanceof Error;
    }
    
    default Optional<T> valor() {
        return this instanceof Exito<T> e ? Optional.of(e.valor()) : Optional.empty();
    }
    
    default <U> ResultadoAccion<U> map(java.util.function.Function<T, U> fn) {
        return switch (this) {
            case Exito<T> e -> new Exito<>(fn.apply(e.valor()), e.metadata());
            case Error<T> e -> new Error<>(e.codigo(), e.mensaje(), e.detalles());
        };
    }
    
    default <U> ResultadoAccion<U> flatMap(java.util.function.Function<T, ResultadoAccion<U>> fn) {
        return switch (this) {
            case Exito<T> e -> fn.apply(e.valor());
            case Error<T> e -> new Error<>(e.codigo(), e.mensaje(), e.detalles());
        };
    }
}
```

### 1.2 Motor de Sincronización

```java
// nucleo/sincronizacion/RegistroAccion.java
package com.example.conceptos.nucleo.sincronizacion;

import java.time.Instant;
import java.util.*;

/**
 * Registro inmutable de una acción ejecutada.
 * Contiene procedencia para debugging.
 */
public record RegistroAccion(
    UUID id,
    UUID flujoId,                    // Token de flujo (Sección 6.3)
    String concepto,                 // ej: "Password"
    String accion,                   // ej: "validar"
    Map<String, Object> entrada,     // Argumentos nombrados
    Map<String, Object> salida,      // Resultado
    boolean esExito,
    Instant timestamp,
    UUID sincronizacionOrigen,       // Procedencia (Sección 6.6)
    Set<UUID> accionesPredecesoras   // Para rastreo causal
) {
    public RegistroAccion {
        entrada = Map.copyOf(entrada);
        salida = salida != null ? Map.copyOf(salida) : Map.of();
        accionesPredecesoras = Set.copyOf(accionesPredecesoras);
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private UUID id = UUID.randomUUID();
        private UUID flujoId;
        private String concepto;
        private String accion;
        private Map<String, Object> entrada = new HashMap<>();
        private Map<String, Object> salida = new HashMap<>();
        private boolean esExito;
        private Instant timestamp = Instant.now();
        private UUID sincronizacionOrigen;
        private Set<UUID> accionesPredecesoras = new HashSet<>();
        
        public Builder flujoId(UUID flujoId) { this.flujoId = flujoId; return this; }
        public Builder concepto(String concepto) { this.concepto = concepto; return this; }
        public Builder accion(String accion) { this.accion = accion; return this; }
        public Builder entrada(Map<String, Object> entrada) { this.entrada = entrada; return this; }
        public Builder salida(Map<String, Object> salida) { this.salida = salida; return this; }
        public Builder esExito(boolean esExito) { this.esExito = esExito; return this; }
        public Builder sincronizacionOrigen(UUID id) { this.sincronizacionOrigen = id; return this; }
        public Builder predecesor(UUID id) { this.accionesPredecesoras.add(id); return this; }
        
        public RegistroAccion build() {
            return new RegistroAccion(id, flujoId, concepto, accion, entrada, salida, 
                                       esExito, timestamp, sincronizacionOrigen, accionesPredecesoras);
        }
    }
}
```

```java
// nucleo/sincronizacion/Sincronizacion.java
package com.example.conceptos.nucleo.sincronizacion;

import java.util.*;

/**
 * Define una sincronización entre conceptos.
 * 
 * 🏗️ ARQUITECTO: Provee esta interfaz y el DSL.
 * 🤖 IA: Genera implementaciones desde prompts.
 * 👨‍💻 DEV: Revisa y ajusta las sincronizaciones generadas.
 */
public interface Sincronizacion {
    
    /** Identificador único de esta sincronización */
    UUID id();
    
    /** Nombre descriptivo para debugging */
    String nombre();
    
    /** 
     * Cláusula WHEN: ¿Qué completaciones disparan esta sync?
     * Retorna los patrones que deben coincidir.
     */
    List<PatronAccion> when();
    
    /**
     * Cláusula WHERE: Consultas adicionales al estado.
     * @param bindings Variables enlazadas desde WHEN
     * @return Lista de bindings extendidos (puede ser múltiple)
     */
    default List<Map<String, Object>> where(Map<String, Object> bindings) {
        return List.of(bindings); // Por defecto, pasa los bindings sin cambio
    }
    
    /**
     * Cláusula THEN: ¿Qué acciones invocar?
     * @param bindings Variables enlazadas desde WHEN + WHERE
     * @return Acciones a ejecutar
     */
    List<InvocacionAccion> then(Map<String, Object> bindings);
    
    /** Patrón para coincidir acciones completadas */
    record PatronAccion(
        String concepto,
        String accion,
        Map<String, Object> entradaEsperada,  // Valores fijos o null=variable
        Map<String, String> bindingsEntrada,   // Nombre campo -> nombre variable
        Map<String, String> bindingsSalida,    // Nombre campo -> nombre variable
        Boolean requiereExito                  // null=cualquiera, true=solo éxito, false=solo error
    ) {}
    
    /** Invocación de acción a ejecutar */
    record InvocacionAccion(
        String concepto,
        String accion,
        Map<String, Object> argumentos
    ) {}
}
```

```java
// nucleo/sincronizacion/MotorSincronizacion.java
package com.example.conceptos.nucleo.sincronizacion;

import com.example.conceptos.nucleo.concepto.ResultadoAccion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Motor que ejecuta sincronizaciones cuando se completan acciones.
 * 
 * Implementa:
 * - Sección 6.3: Tokens de flujo para agrupar acciones causalmente relacionadas
 * - Sección 6.6: Procedencia y consistencia de disparo (idempotencia)
 */
@Component
public class MotorSincronizacion {
    
    private static final Logger log = LoggerFactory.getLogger(MotorSincronizacion.class);
    
    // Registro de acciones (en producción sería persistente)
    private final List<RegistroAccion> registroAcciones = Collections.synchronizedList(new ArrayList<>());
    
    // Sincronizaciones registradas
    private final List<Sincronizacion> sincronizaciones = new ArrayList<>();
    
    // Ejecutores de acciones por concepto
    private final Map<String, Map<String, Function<Map<String, Object>, ResultadoAccion<?>>>> ejecutores = new ConcurrentHashMap<>();
    
    // Aristas de sincronización ya ejecutadas (para idempotencia)
    private final Set<String> aristasSincronizacion = ConcurrentHashMap.newKeySet();
    
    public void registrarSincronizacion(Sincronizacion sync) {
        sincronizaciones.add(sync);
        log.info("Sincronización registrada: {}", sync.nombre());
    }
    
    public <T> void registrarEjecutor(String concepto, String accion, 
                                       Function<Map<String, Object>, ResultadoAccion<T>> ejecutor) {
        ejecutores
            .computeIfAbsent(concepto, k -> new ConcurrentHashMap<>())
            .put(accion, args -> ejecutor.apply(args));
    }
    
    /**
     * Punto de entrada: inicia un flujo desde una acción externa (ej: Web/request).
     */
    public RegistroAccion iniciarFlujo(String concepto, String accion, Map<String, Object> entrada) {
        UUID flujoId = UUID.randomUUID();
        return ejecutarAccion(flujoId, concepto, accion, entrada, null, Set.of());
    }
    
    /**
     * Ejecuta una acción y dispara sincronizaciones en cascada.
     */
    private RegistroAccion ejecutarAccion(UUID flujoId, String concepto, String accion,
                                          Map<String, Object> entrada, UUID syncOrigen, 
                                          Set<UUID> predecesores) {
        
        log.debug("Ejecutando {}/{} con entrada: {}", concepto, accion, entrada);
        
        // 1. Buscar y ejecutar la acción
        var ejecutor = ejecutores.getOrDefault(concepto, Map.of()).get(accion);
        ResultadoAccion<?> resultado;
        Map<String, Object> salida;
        boolean esExito;
        
        if (ejecutor != null) {
            resultado = ejecutor.apply(entrada);
            esExito = resultado.esExito();
            salida = extraerSalida(resultado);
        } else {
            // Acción sin ejecutor (ej: Web/request que solo registra)
            resultado = ResultadoAccion.exito(entrada);
            esExito = true;
            salida = entrada;
        }
        
        // 2. Registrar la completación
        RegistroAccion registro = RegistroAccion.builder()
            .flujoId(flujoId)
            .concepto(concepto)
            .accion(accion)
            .entrada(entrada)
            .salida(salida)
            .esExito(esExito)
            .sincronizacionOrigen(syncOrigen)
            .build();
        predecesores.forEach(registro.builder()::predecesor);
        
        registroAcciones.add(registro);
        log.info("Acción completada: {}/{} -> {}", concepto, accion, esExito ? "éxito" : "error");
        
        // 3. Disparar sincronizaciones
        dispararSincronizaciones(registro);
        
        return registro;
    }
    
    private void dispararSincronizaciones(RegistroAccion completacion) {
        for (Sincronizacion sync : sincronizaciones) {
            // Verificar idempotencia (Sección 6.6)
            String aristaId = completacion.id() + ":" + sync.id();
            if (aristasSincronizacion.contains(aristaId)) {
                continue; // Ya procesada
            }
            
            // Intentar coincidir con la cláusula WHEN
            var bindingsOpt = coincidirWhen(sync.when(), completacion);
            if (bindingsOpt.isEmpty()) {
                continue;
            }
            
            Map<String, Object> bindings = bindingsOpt.get();
            
            // Ejecutar cláusula WHERE
            List<Map<String, Object>> bindingsExtendidos = sync.where(bindings);
            
            // Marcar como procesada (antes de ejecutar para idempotencia)
            aristasSincronizacion.add(aristaId);
            
            // Ejecutar cláusula THEN para cada binding
            for (Map<String, Object> b : bindingsExtendidos) {
                log.info("Sync disparada: {} con bindings: {}", sync.nombre(), b);
                
                for (var invocacion : sync.then(b)) {
                    ejecutarAccion(
                        completacion.flujoId(),
                        invocacion.concepto(),
                        invocacion.accion(),
                        invocacion.argumentos(),
                        sync.id(),
                        Set.of(completacion.id())
                    );
                }
            }
        }
    }
    
    private Optional<Map<String, Object>> coincidirWhen(List<Sincronizacion.PatronAccion> patrones,
                                                         RegistroAccion registro) {
        Map<String, Object> bindings = new HashMap<>();
        
        for (var patron : patrones) {
            // Verificar concepto y acción
            if (!patron.concepto().equals(registro.concepto()) ||
                !patron.accion().equals(registro.accion())) {
                return Optional.empty();
            }
            
            // Verificar éxito/error si se especifica
            if (patron.requiereExito() != null && patron.requiereExito() != registro.esExito()) {
                return Optional.empty();
            }
            
            // Verificar valores fijos de entrada
            if (patron.entradaEsperada() != null) {
                for (var entry : patron.entradaEsperada().entrySet()) {
                    if (!Objects.equals(registro.entrada().get(entry.getKey()), entry.getValue())) {
                        return Optional.empty();
                    }
                }
            }
            
            // Extraer bindings de entrada
            if (patron.bindingsEntrada() != null) {
                for (var entry : patron.bindingsEntrada().entrySet()) {
                    bindings.put(entry.getValue(), registro.entrada().get(entry.getKey()));
                }
            }
            
            // Extraer bindings de salida
            if (patron.bindingsSalida() != null) {
                for (var entry : patron.bindingsSalida().entrySet()) {
                    bindings.put(entry.getValue(), registro.salida().get(entry.getKey()));
                }
            }
        }
        
        return Optional.of(bindings);
    }
    
    private Map<String, Object> extraerSalida(ResultadoAccion<?> resultado) {
        return switch (resultado) {
            case ResultadoAccion.Exito<?> e -> {
                Object valor = e.valor();
                if (valor instanceof Map<?,?> m) {
                    yield new HashMap<>((Map<String, Object>) m);
                }
                yield Map.of("valor", valor);
            }
            case ResultadoAccion.Error<?> e -> Map.of(
                "error", e.codigo(),
                "mensaje", e.mensaje()
            );
        };
    }
    
    // Para testing y debugging
    public List<RegistroAccion> obtenerRegistrosPorFlujo(UUID flujoId) {
        return registroAcciones.stream()
            .filter(r -> r.flujoId().equals(flujoId))
            .toList();
    }
    
    public void limpiar() {
        registroAcciones.clear();
        aristasSincronizacion.clear();
    }
}
```

---

## 2. Conceptos (Lo que genera la IA con supervisión del Dev)

### 2.1 Concepto Password (Con Validación ANTES de Crear)

```java
// conceptos/password/PasswordConcepto.java
package com.example.conceptos.conceptos.password;

import com.example.conceptos.nucleo.concepto.*;

/**
 * concept Password [P, U]
 * purpose: autenticar usuarios mediante contraseña
 * 
 * state:
 *   passwords: set P
 *   user: P -> U
 *   hash: P -> string
 * 
 * 🤖 IA: Generó esta especificación desde el prompt:
 *        "Create a Password concept for user authentication"
 * 
 * 👨‍💻 DEV: Removió reset/completeReset para manejar con JWT
 */
@Concepto(
    nombre = "Password",
    proposito = "autenticar usuarios mediante contraseña",
    version = "1.0"
)
public class PasswordConcepto {
    // Marker class - la lógica está en PasswordAcciones
}
```

```java
// conceptos/password/PasswordAcciones.java
package com.example.conceptos.conceptos.password;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Acciones del concepto Password.
 * 
 * ⚠️ IMPORTANTE: Todas las acciones son FUNCIONES PURAS.
 * - No acceden a base de datos directamente
 * - Reciben estado, retornan nuevo estado + resultado
 * - Los efectos secundarios se manejan en el adaptador
 * 
 * 🤖 IA: Genera estas funciones desde la especificación del concepto.
 */
@Component
public class PasswordAcciones {
    
    // Reglas de validación (configurables)
    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPER = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWER = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");
    
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * action validate [password: string] => [valid: boolean]
     * 
     * ✅ VALIDAR ANTES DE CREAR (Sección 7.4 del paper)
     * Esta acción permite validar el password ANTES de crear el usuario,
     * evitando el problema de compensación donde el usuario se crea
     * pero el password falla.
     */
    @Accion(nombre = "validar", descripcion = "Valida formato de contraseña sin crear")
    public ResultadoAccion<Map<String, Object>> validar(Map<String, Object> entrada) {
        String password = (String) entrada.get("password");
        
        if (password == null || password.isBlank()) {
            return ResultadoAccion.error("PASS_EMPTY", "La contraseña no puede estar vacía");
        }
        
        if (password.length() < MIN_LENGTH) {
            return ResultadoAccion.error("PASS_SHORT", 
                "La contraseña debe tener al menos " + MIN_LENGTH + " caracteres");
        }
        
        if (!HAS_UPPER.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_UPPER", 
                "La contraseña debe contener al menos una mayúscula");
        }
        
        if (!HAS_LOWER.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_LOWER", 
                "La contraseña debe contener al menos una minúscula");
        }
        
        if (!HAS_DIGIT.matcher(password).find()) {
            return ResultadoAccion.error("PASS_NO_DIGIT", 
                "La contraseña debe contener al menos un número");
        }
        
        return ResultadoAccion.exito(Map.of("valid", true, "password", password));
    }
    
    /**
     * action set [user: U; password: string] => [user: U]
     * Crea el hash y lo asocia al usuario.
     * Solo se llama DESPUÉS de validar exitosamente.
     */
    @Accion(nombre = "establecer", descripcion = "Establece contraseña para usuario")
    public ResultadoAccion<Map<String, Object>> establecer(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String password = (String) entrada.get("password");
        
        // Crear hash (función pura - determinista para misma entrada)
        String hash = encoder.encode(password);
        
        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "hash", hash,
            "passwordId", UUID.randomUUID()
        ));
    }
    
    /**
     * action authenticate [user: U; password: string] => [authenticated: boolean]
     */
    @Accion(nombre = "autenticar", descripcion = "Verifica credenciales")
    public ResultadoAccion<Map<String, Object>> autenticar(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String password = (String) entrada.get("password");
        String hashAlmacenado = (String) entrada.get("hashAlmacenado");
        
        if (hashAlmacenado == null) {
            return ResultadoAccion.error("USER_NOT_FOUND", "Usuario no encontrado");
        }
        
        boolean matches = encoder.matches(password, hashAlmacenado);
        
        if (!matches) {
            return ResultadoAccion.error("INVALID_CREDENTIALS", "Credenciales inválidas");
        }
        
        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "authenticated", true
        ));
    }
}
```

```java
// conceptos/password/PasswordRepositorio.java
package com.example.conceptos.conceptos.password;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto para persistencia del concepto Password.
 * 
 * 🏗️ ARQUITECTO: Define la interfaz (borde).
 * 👨‍💻 DEV: Implementa el adaptador JPA.
 */
public interface PasswordRepositorio {
    void guardar(UUID passwordId, UUID userId, String hash);
    Optional<String> buscarHashPorUsuario(UUID userId);
    boolean existeParaUsuario(UUID userId);
}
```

```java
// conceptos/password/PasswordEntidad.java
package com.example.conceptos.conceptos.password;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "passwords")
public class PasswordEntidad {
    
    @Id
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private UUID userId;
    
    @Column(nullable = false)
    private String hash;
    
    // JPA
    protected PasswordEntidad() {}
    
    public PasswordEntidad(UUID id, UUID userId, String hash) {
        this.id = id;
        this.userId = userId;
        this.hash = hash;
    }
    
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getHash() { return hash; }
}
```

```java
// conceptos/password/PasswordAdaptadorJpa.java
package com.example.conceptos.conceptos.password;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

interface PasswordJpaRepository extends JpaRepository<PasswordEntidad, UUID> {
    Optional<PasswordEntidad> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}

@Repository
public class PasswordAdaptadorJpa implements PasswordRepositorio {
    
    private final PasswordJpaRepository jpa;
    
    public PasswordAdaptadorJpa(PasswordJpaRepository jpa) {
        this.jpa = jpa;
    }
    
    @Override
    public void guardar(UUID passwordId, UUID userId, String hash) {
        jpa.save(new PasswordEntidad(passwordId, userId, hash));
    }
    
    @Override
    public Optional<String> buscarHashPorUsuario(UUID userId) {
        return jpa.findByUserId(userId).map(PasswordEntidad::getHash);
    }
    
    @Override
    public boolean existeParaUsuario(UUID userId) {
        return jpa.existsByUserId(userId);
    }
}
```

### 2.2 Concepto Usuario

```java
// conceptos/usuario/UsuarioConcepto.java
package com.example.conceptos.conceptos.usuario;

import com.example.conceptos.nucleo.concepto.*;

@Concepto(
    nombre = "Usuario",
    proposito = "asociar información identificadora con usuarios",
    version = "1.0"
)
public class UsuarioConcepto {
}
```

```java
// conceptos/usuario/UsuarioAcciones.java
package com.example.conceptos.conceptos.usuario;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class UsuarioAcciones {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private final UsuarioRepositorio repositorio;
    
    public UsuarioAcciones(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }
    
    /**
     * action registrar [user: U; name: string; email: string] => [user: U]
     */
    @Accion(nombre = "registrar", descripcion = "Registra nuevo usuario")
    public ResultadoAccion<Map<String, Object>> registrar(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String nombre = (String) entrada.get("nombre");
        String email = (String) entrada.get("email");
        
        // Validaciones
        if (nombre == null || nombre.isBlank()) {
            return ResultadoAccion.error("NAME_EMPTY", "El nombre es requerido");
        }
        
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            return ResultadoAccion.error("EMAIL_INVALID", "Email inválido");
        }
        
        // Verificar unicidad (consulta al repositorio)
        if (repositorio.existePorNombre(nombre)) {
            return ResultadoAccion.error("NAME_EXISTS", "El nombre ya está en uso");
        }
        
        if (repositorio.existePorEmail(email)) {
            return ResultadoAccion.error("EMAIL_EXISTS", "El email ya está registrado");
        }
        
        return ResultadoAccion.exito(Map.of(
            "userId", userId,
            "nombre", nombre,
            "email", email
        ));
    }
    
    @Accion(nombre = "actualizar", descripcion = "Actualiza datos del usuario")
    public ResultadoAccion<Map<String, Object>> actualizar(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        String nombre = (String) entrada.getOrDefault("nombre", null);
        String email = (String) entrada.getOrDefault("email", null);
        
        // Solo actualizar campos proporcionados
        var resultado = new java.util.HashMap<String, Object>();
        resultado.put("userId", userId);
        
        if (nombre != null) {
            if (repositorio.existePorNombreExcluyendo(nombre, userId)) {
                return ResultadoAccion.error("NAME_EXISTS", "El nombre ya está en uso");
            }
            resultado.put("nombre", nombre);
        }
        
        if (email != null) {
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                return ResultadoAccion.error("EMAIL_INVALID", "Email inválido");
            }
            if (repositorio.existePorEmailExcluyendo(email, userId)) {
                return ResultadoAccion.error("EMAIL_EXISTS", "El email ya está registrado");
            }
            resultado.put("email", email);
        }
        
        return ResultadoAccion.exito(resultado);
    }
}
```

```java
// conceptos/usuario/UsuarioRepositorio.java
package com.example.conceptos.conceptos.usuario;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepositorio {
    void guardar(UUID userId, String nombre, String email);
    Optional<Usuario> buscarPorId(UUID userId);
    Optional<Usuario> buscarPorEmail(String email);
    boolean existePorNombre(String nombre);
    boolean existePorEmail(String email);
    boolean existePorNombreExcluyendo(String nombre, UUID userId);
    boolean existePorEmailExcluyendo(String email, UUID userId);
}

record Usuario(UUID id, String nombre, String email) {}
```

```java
// conceptos/usuario/UsuarioAdaptadorJpa.java
package com.example.conceptos.conceptos.usuario;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
class UsuarioEntidad {
    @Id
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String nombre;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    protected UsuarioEntidad() {}
    
    public UsuarioEntidad(UUID id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }
    
    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEmail(String email) { this.email = email; }
}

interface UsuarioJpaRepository extends JpaRepository<UsuarioEntidad, UUID> {
    Optional<UsuarioEntidad> findByEmail(String email);
    boolean existsByNombre(String nombre);
    boolean existsByEmail(String email);
    boolean existsByNombreAndIdNot(String nombre, UUID id);
    boolean existsByEmailAndIdNot(String email, UUID id);
}

@Repository
public class UsuarioAdaptadorJpa implements UsuarioRepositorio {
    
    private final UsuarioJpaRepository jpa;
    
    public UsuarioAdaptadorJpa(UsuarioJpaRepository jpa) {
        this.jpa = jpa;
    }
    
    @Override
    public void guardar(UUID userId, String nombre, String email) {
        jpa.save(new UsuarioEntidad(userId, nombre, email));
    }
    
    @Override
    public Optional<Usuario> buscarPorId(UUID userId) {
        return jpa.findById(userId)
            .map(e -> new Usuario(e.getId(), e.getNombre(), e.getEmail()));
    }
    
    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return jpa.findByEmail(email)
            .map(e -> new Usuario(e.getId(), e.getNombre(), e.getEmail()));
    }
    
    @Override
    public boolean existePorNombre(String nombre) {
        return jpa.existsByNombre(nombre);
    }
    
    @Override
    public boolean existePorEmail(String email) {
        return jpa.existsByEmail(email);
    }
    
    @Override
    public boolean existePorNombreExcluyendo(String nombre, UUID userId) {
        return jpa.existsByNombreAndIdNot(nombre, userId);
    }
    
    @Override
    public boolean existePorEmailExcluyendo(String email, UUID userId) {
        return jpa.existsByEmailAndIdNot(email, userId);
    }
}
```

### 2.3 Concepto Perfil

```java
// conceptos/perfil/PerfilAcciones.java
package com.example.conceptos.conceptos.perfil;

import com.example.conceptos.nucleo.concepto.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class PerfilAcciones {
    
    @Accion(nombre = "crear", descripcion = "Crea perfil por defecto para usuario")
    public ResultadoAccion<Map<String, Object>> crear(Map<String, Object> entrada) {
        UUID userId = (UUID) entrada.get("userId");
        UUID perfilId = UUID.randomUUID();
        
        return ResultadoAccion.exito(Map.of(
            "perfilId", perfilId,
            "userId", userId,
            "bio", "",      // Bio vacía por defecto
            "imagen", ""    // Imagen vacía por defecto
        ));
    }
    
    @Accion(nombre = "actualizar", descripcion = "Actualiza bio o imagen del perfil")
    public ResultadoAccion<Map<String, Object>> actualizar(Map<String, Object> entrada) {
        UUID perfilId = (UUID) entrada.get("perfilId");
        String bio = (String) entrada.getOrDefault("bio", null);
        String imagen = (String) entrada.getOrDefault("imagen", null);
        
        var resultado = new java.util.HashMap<String, Object>();
        resultado.put("perfilId", perfilId);
        
        if (bio != null) {
            resultado.put("bio", bio);
        }
        
        if (imagen != null) {
            // Validar URL de imagen
            if (!imagen.isBlank() && !imagen.matches("^https?://.*")) {
                return ResultadoAccion.error("IMAGEN_INVALIDA", 
                    "La imagen debe ser una URL válida");
            }
            resultado.put("imagen", imagen);
        }
        
        return ResultadoAccion.exito(resultado);
    }
}
```

---

## 3. Sincronizaciones (Lo que desarrolla el Dev con apoyo de IA)

```java
// sincronizaciones/RegistroSincronizaciones.java
package com.example.conceptos.sincronizaciones;

import com.example.conceptos.nucleo.sincronizacion.*;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Sincronizaciones para el flujo de registro de usuario.
 * 
 * 🤖 IA: Genera estas sincronizaciones desde prompts como:
 *        "Create syncs for user registration that validates password first"
 * 
 * 👨‍💻 DEV: Revisa, prueba y ajusta según requisitos.
 * 
 * ✅ PATRÓN VALIDAR ANTES DE CREAR:
 * 
 * Flujo CORRECTO (implementado aquí):
 *   1. Web/request → Password/validar
 *   2. Password/validar[éxito] → Usuario/registrar  
 *   3. Usuario/registrar[éxito] → Password/establecer
 *   4. Usuario/registrar[éxito] → Perfil/crear
 *   5. Perfil/crear[éxito] → Web/responder
 * 
 * Flujo INCORRECTO (problema del paper):
 *   1. Web/request → Usuario/registrar  ❌ Crea usuario primero
 *   2. Usuario/registrar → Password/establecer ❌ Si falla, usuario ya existe
 */
@Component
public class RegistroSincronizaciones {
    
    private final MotorSincronizacion motor;
    
    public RegistroSincronizaciones(MotorSincronizacion motor) {
        this.motor = motor;
        registrarSincronizaciones();
    }
    
    private void registrarSincronizaciones() {
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 1: Al recibir request de registro → Validar password PRIMERO
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "ValidarPasswordRegistro"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(new PatronAccion(
                    "Web", "request",
                    Map.of("metodo", "registro"),  // Solo requests de registro
                    Map.of("password", "password"), // Extraer password
                    Map.of("requestId", "requestId"),
                    true
                ));
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Password", "validar",
                    Map.of("password", bindings.get("password"))
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 2: Si validación falla → Responder con error
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "ResponderPasswordInvalido"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(
                    new PatronAccion(
                        "Web", "request",
                        Map.of("metodo", "registro"),
                        Map.of(),
                        Map.of("requestId", "requestId"),
                        true
                    ),
                    new PatronAccion(
                        "Password", "validar",
                        null,
                        Map.of(),
                        Map.of("error", "error", "mensaje", "mensaje"),
                        false  // Requiere ERROR
                    )
                );
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Web", "responder",
                    Map.of(
                        "requestId", bindings.get("requestId"),
                        "codigo", 422,
                        "error", bindings.get("error"),
                        "mensaje", bindings.get("mensaje")
                    )
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 3: Si password válido → AHORA SÍ crear usuario
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "CrearUsuarioSiPasswordValido"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(
                    new PatronAccion(
                        "Web", "request",
                        Map.of("metodo", "registro"),
                        Map.of("nombre", "nombre", "email", "email", "password", "password"),
                        Map.of("requestId", "requestId"),
                        true
                    ),
                    new PatronAccion(
                        "Password", "validar",
                        null,
                        Map.of(),
                        Map.of(),
                        true  // Requiere ÉXITO
                    )
                );
            }
            
            @Override
            public List<Map<String, Object>> where(Map<String, Object> bindings) {
                // Generar UUID para el nuevo usuario
                UUID userId = UUID.randomUUID();
                var extended = new HashMap<>(bindings);
                extended.put("userId", userId);
                return List.of(extended);
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Usuario", "registrar",
                    Map.of(
                        "userId", bindings.get("userId"),
                        "nombre", bindings.get("nombre"),
                        "email", bindings.get("email")
                    )
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 4: Si usuario creado → Establecer password
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "EstablecerPasswordDeUsuario"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(
                    new PatronAccion(
                        "Web", "request",
                        Map.of("metodo", "registro"),
                        Map.of("password", "password"),
                        Map.of(),
                        true
                    ),
                    new PatronAccion(
                        "Usuario", "registrar",
                        null,
                        Map.of(),
                        Map.of("userId", "userId"),
                        true  // Solo si usuario se creó exitosamente
                    )
                );
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Password", "establecer",
                    Map.of(
                        "userId", bindings.get("userId"),
                        "password", bindings.get("password")
                    )
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 5: Si usuario creado → Crear perfil por defecto
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "CrearPerfilPorDefecto"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(new PatronAccion(
                    "Usuario", "registrar",
                    null,
                    Map.of(),
                    Map.of("userId", "userId"),
                    true
                ));
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Perfil", "crear",
                    Map.of("userId", bindings.get("userId"))
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 6: Si todo ok → Responder éxito
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "ResponderRegistroExitoso"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(
                    new PatronAccion(
                        "Web", "request",
                        Map.of("metodo", "registro"),
                        Map.of(),
                        Map.of("requestId", "requestId"),
                        true
                    ),
                    new PatronAccion(
                        "Usuario", "registrar",
                        null, Map.of(),
                        Map.of("userId", "userId", "nombre", "nombre", "email", "email"),
                        true
                    ),
                    new PatronAccion(
                        "Perfil", "crear",
                        null, Map.of(),
                        Map.of("perfilId", "perfilId"),
                        true
                    )
                );
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Web", "responder",
                    Map.of(
                        "requestId", bindings.get("requestId"),
                        "codigo", 201,
                        "body", Map.of(
                            "user", Map.of(
                                "id", bindings.get("userId"),
                                "username", bindings.get("nombre"),
                                "email", bindings.get("email")
                            )
                        )
                    )
                ));
            }
        });
        
        // ═══════════════════════════════════════════════════════════════
        // SYNC 7: Si usuario falla → Responder error (sin compensación!)
        // ═══════════════════════════════════════════════════════════════
        motor.registrarSincronizacion(new Sincronizacion() {
            private final UUID id = UUID.randomUUID();
            
            @Override public UUID id() { return id; }
            @Override public String nombre() { return "ResponderErrorUsuario"; }
            
            @Override
            public List<PatronAccion> when() {
                return List.of(
                    new PatronAccion(
                        "Web", "request",
                        Map.of("metodo", "registro"),
                        Map.of(),
                        Map.of("requestId", "requestId"),
                        true
                    ),
                    new PatronAccion(
                        "Usuario", "registrar",
                        null, Map.of(),
                        Map.of("error", "error", "mensaje", "mensaje"),
                        false  // Error
                    )
                );
            }
            
            @Override
            public List<InvocacionAccion> then(Map<String, Object> bindings) {
                return List.of(new InvocacionAccion(
                    "Web", "responder",
                    Map.of(
                        "requestId", bindings.get("requestId"),
                        "codigo", 422,
                        "error", bindings.get("error"),
                        "mensaje", bindings.get("mensaje")
                    )
                ));
            }
        });
    }
}
```

---

## 4. Borde Web (Controlador)

```java
// conceptos/web/WebControlador.java
package com.example.conceptos.conceptos.web;

import com.example.conceptos.nucleo.sincronizacion.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.*;

/**
 * Concepto Web (Bootstrap) - Punto de entrada al sistema.
 * 
 * Encapsula HTTP y traduce requests a acciones del motor.
 */
@RestController
@RequestMapping("/api")
public class WebControlador {
    
    private final MotorSincronizacion motor;
    
    // Para respuestas asíncronas
    private final Map<UUID, CompletableFuture<Map<String, Object>>> respuestasPendientes = 
        new ConcurrentHashMap<>();
    
    public WebControlador(MotorSincronizacion motor) {
        this.motor = motor;
        registrarEjecutorRespuesta();
    }
    
    private void registrarEjecutorRespuesta() {
        motor.registrarEjecutor("Web", "responder", args -> {
            UUID requestId = (UUID) args.get("requestId");
            var futuro = respuestasPendientes.get(requestId);
            if (futuro != null) {
                futuro.complete(args);
            }
            return com.example.conceptos.nucleo.concepto.ResultadoAccion.exito(args);
        });
    }
    
    @PostMapping("/users")
    public ResponseEntity<?> registrarUsuario(@RequestBody RegistroRequest request) {
        UUID requestId = UUID.randomUUID();
        var futuro = new CompletableFuture<Map<String, Object>>();
        respuestasPendientes.put(requestId, futuro);
        
        try {
            // Iniciar flujo con Web/request
            motor.iniciarFlujo("Web", "request", Map.of(
                "metodo", "registro",
                "requestId", requestId,
                "nombre", request.username(),
                "email", request.email(),
                "password", request.password()
            ));
            
            // Esperar respuesta (timeout 5s)
            var respuesta = futuro.get(5, TimeUnit.SECONDS);
            int codigo = (int) respuesta.get("codigo");
            
            if (codigo >= 400) {
                return ResponseEntity.status(codigo).body(Map.of(
                    "error", respuesta.get("error"),
                    "message", respuesta.get("mensaje")
                ));
            }
            
            return ResponseEntity.status(codigo).body(respuesta.get("body"));
            
        } catch (TimeoutException e) {
            return ResponseEntity.status(504).body(Map.of("error", "Timeout"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        } finally {
            respuestasPendientes.remove(requestId);
        }
    }
    
    record RegistroRequest(String username, String email, String password) {}
}
```

---

## 5. Pruebas

### 5.1 Pruebas Unitarias (Funciones Puras)

```java
// test/unitarias/PasswordAccionesTest.java
package com.example.conceptos.unitarias;

import com.example.conceptos.conceptos.password.PasswordAcciones;
import com.example.conceptos.nucleo.concepto.ResultadoAccion;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Test de funciones puras - sin base de datos, sin Spring.
 */
class PasswordAccionesTest {
    
    private PasswordAcciones acciones;
    
    @BeforeEach
    void setUp() {
        acciones = new PasswordAcciones();
    }
    
    @Nested
    @DisplayName("Acción: validar")
    class ValidarTests {
        
        @Test
        @DisplayName("Password válido retorna éxito")
        void passwordValidoRetornaExito() {
            var resultado = acciones.validar(Map.of("password", "SecurePass123"));
            
            assertThat(resultado.esExito()).isTrue();
            assertThat(resultado.valor()).isPresent();
            assertThat(resultado.valor().get()).containsEntry("valid", true);
        }
        
        @Test
        @DisplayName("Password vacío retorna error PASS_EMPTY")
        void passwordVacioRetornaError() {
            var resultado = acciones.validar(Map.of("password", ""));
            
            assertThat(resultado.esError()).isTrue();
            assertThat(resultado).isInstanceOfSatisfying(
                ResultadoAccion.Error.class,
                error -> assertThat(error.codigo()).isEqualTo("PASS_EMPTY")
            );
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"short", "1234567"})
        @DisplayName("Password corto retorna error PASS_SHORT")
        void passwordCortoRetornaError(String password) {
            var resultado = acciones.validar(Map.of("password", password));
            
            assertThat(resultado.esError()).isTrue();
            assertThat(resultado).isInstanceOfSatisfying(
                ResultadoAccion.Error.class,
                error -> assertThat(error.codigo()).isEqualTo("PASS_SHORT")
            );
        }
        
        @Test
        @DisplayName("Password sin mayúscula retorna error")
        void passwordSinMayusculaRetornaError() {
            var resultado = acciones.validar(Map.of("password", "password123"));
            
            assertThat(resultado.esError()).isTrue();
            assertThat(resultado).isInstanceOfSatisfying(
                ResultadoAccion.Error.class,
                error -> assertThat(error.codigo()).isEqualTo("PASS_NO_UPPER")
            );
        }
        
        @Test
        @DisplayName("Password sin número retorna error")
        void passwordSinNumeroRetornaError() {
            var resultado = acciones.validar(Map.of("password", "PasswordSinNumero"));
            
            assertThat(resultado.esError()).isTrue();
            assertThat(resultado).isInstanceOfSatisfying(
                ResultadoAccion.Error.class,
                error -> assertThat(error.codigo()).isEqualTo("PASS_NO_DIGIT")
            );
        }
    }
    
    @Nested
    @DisplayName("Acción: establecer")
    class EstablecerTests {
        
        @Test
        @DisplayName("Genera hash diferente al password original")
        void generaHashDiferente() {
            var resultado = acciones.establecer(Map.of(
                "userId", java.util.UUID.randomUUID(),
                "password", "SecurePass123"
            ));
            
            assertThat(resultado.esExito()).isTrue();
            var salida = resultado.valor().orElseThrow();
            assertThat(salida.get("hash")).isNotEqualTo("SecurePass123");
        }
    }
}
```

### 5.2 Pruebas de Integración (Flujo Completo)

```java
// test/integracion/RegistroFlujoTest.java
package com.example.conceptos.integracion;

import com.example.conceptos.conceptos.password.*;
import com.example.conceptos.conceptos.perfil.PerfilAcciones;
import com.example.conceptos.conceptos.usuario.*;
import com.example.conceptos.nucleo.sincronizacion.*;
import com.example.conceptos.sincronizaciones.RegistroSincronizaciones;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test de integración del flujo completo de registro.
 * Verifica el patrón "validar antes de crear".
 */
class RegistroFlujoTest {
    
    private MotorSincronizacion motor;
    private UsuarioRepositorio usuarioRepo;
    
    @BeforeEach
    void setUp() {
        motor = new MotorSincronizacion();
        usuarioRepo = Mockito.mock(UsuarioRepositorio.class);
        
        // Registrar ejecutores de acciones
        var passwordAcciones = new PasswordAcciones();
        var usuarioAcciones = new UsuarioAcciones(usuarioRepo);
        var perfilAcciones = new PerfilAcciones();
        
        motor.registrarEjecutor("Password", "validar", passwordAcciones::validar);
        motor.registrarEjecutor("Password", "establecer", passwordAcciones::establecer);
        motor.registrarEjecutor("Usuario", "registrar", usuarioAcciones::registrar);
        motor.registrarEjecutor("Perfil", "crear", perfilAcciones::crear);
        motor.registrarEjecutor("Web", "responder", args -> 
            com.example.conceptos.nucleo.concepto.ResultadoAccion.exito(args));
        
        // Registrar sincronizaciones
        new RegistroSincronizaciones(motor);
    }
    
    @Test
    @DisplayName("✅ Password inválido NO crea usuario (validar antes de crear)")
    void passwordInvalidoNoCreausuario() {
        // Given: usuario no existe
        when(usuarioRepo.existePorNombre(any())).thenReturn(false);
        when(usuarioRepo.existePorEmail(any())).thenReturn(false);
        
        // When: intento de registro con password inválido
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "registro",
            "requestId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "test@example.com",
            "password", "weak"  // Password inválido
        ));
        
        // Then: Usuario/registrar NUNCA se ejecuta
        var registros = motor.obtenerRegistrosPorFlujo(
            motor.obtenerRegistrosPorFlujo(null).get(0).flujoId()
        );
        
        boolean usuarioRegistrado = registros.stream()
            .anyMatch(r -> r.concepto().equals("Usuario") && r.accion().equals("registrar"));
        
        assertThat(usuarioRegistrado).isFalse();
        
        // Verificar que Password/validar falló
        var validacion = registros.stream()
            .filter(r -> r.concepto().equals("Password") && r.accion().equals("validar"))
            .findFirst()
            .orElseThrow();
        
        assertThat(validacion.esExito()).isFalse();
        assertThat(validacion.salida()).containsKey("error");
    }
    
    @Test
    @DisplayName("✅ Password válido SÍ crea usuario y perfil")
    void passwordValidoCreaTodo() {
        // Given
        when(usuarioRepo.existePorNombre(any())).thenReturn(false);
        when(usuarioRepo.existePorEmail(any())).thenReturn(false);
        
        // When
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "registro",
            "requestId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "test@example.com",
            "password", "SecurePass123"  // Password válido
        ));
        
        // Then: Verificar secuencia correcta
        var registros = motor.obtenerRegistrosPorFlujo(
            motor.obtenerRegistrosPorFlujo(null).get(0).flujoId()
        );
        
        // Password/validar → éxito
        var validacion = buscarRegistro(registros, "Password", "validar");
        assertThat(validacion.esExito()).isTrue();
        
        // Usuario/registrar → éxito (DESPUÉS de validar)
        var usuarioReg = buscarRegistro(registros, "Usuario", "registrar");
        assertThat(usuarioReg.esExito()).isTrue();
        assertThat(usuarioReg.timestamp()).isAfter(validacion.timestamp());
        
        // Password/establecer → éxito
        var passwordSet = buscarRegistro(registros, "Password", "establecer");
        assertThat(passwordSet.esExito()).isTrue();
        
        // Perfil/crear → éxito
        var perfilCrear = buscarRegistro(registros, "Perfil", "crear");
        assertThat(perfilCrear.esExito()).isTrue();
        
        // Web/responder con código 201
        var respuesta = buscarRegistro(registros, "Web", "responder");
        assertThat(respuesta.entrada()).containsEntry("codigo", 201);
    }
    
    @Test
    @DisplayName("✅ Email duplicado falla sin crear password ni perfil")
    void emailDuplicadoNoCreaNada() {
        // Given: email ya existe
        when(usuarioRepo.existePorNombre(any())).thenReturn(false);
        when(usuarioRepo.existePorEmail("existe@example.com")).thenReturn(true);
        
        // When
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "registro",
            "requestId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "existe@example.com",
            "password", "SecurePass123"
        ));
        
        // Then
        var registros = motor.obtenerRegistrosPorFlujo(
            motor.obtenerRegistrosPorFlujo(null).get(0).flujoId()
        );
        
        // Usuario/registrar falla
        var usuarioReg = buscarRegistro(registros, "Usuario", "registrar");
        assertThat(usuarioReg.esExito()).isFalse();
        assertThat(usuarioReg.salida()).containsEntry("error", "EMAIL_EXISTS");
        
        // Password/establecer NUNCA se ejecuta
        boolean passwordEstablecido = registros.stream()
            .anyMatch(r -> r.concepto().equals("Password") && r.accion().equals("establecer"));
        assertThat(passwordEstablecido).isFalse();
        
        // Perfil/crear NUNCA se ejecuta  
        boolean perfilCreado = registros.stream()
            .anyMatch(r -> r.concepto().equals("Perfil") && r.accion().equals("crear"));
        assertThat(perfilCreado).isFalse();
    }
    
    @Test
    @DisplayName("✅ Segundo intento con password corregido funciona")
    void reintentoConPasswordCorregidoFunciona() {
        when(usuarioRepo.existePorNombre(any())).thenReturn(false);
        when(usuarioRepo.existePorEmail(any())).thenReturn(false);
        
        // Primer intento - password inválido
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "registro",
            "requestId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "test@example.com",
            "password", "weak"
        ));
        
        motor.limpiar();
        
        // Segundo intento - password válido
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "registro",
            "requestId", UUID.randomUUID(),
            "nombre", "testuser",
            "email", "test@example.com",
            "password", "SecurePass123"
        ));
        
        var registros = motor.obtenerRegistrosPorFlujo(
            motor.obtenerRegistrosPorFlujo(null).get(0).flujoId()
        );
        
        // Debe crear usuario exitosamente
        var usuarioReg = buscarRegistro(registros, "Usuario", "registrar");
        assertThat(usuarioReg.esExito()).isTrue();
    }
    
    private RegistroAccion buscarRegistro(List<RegistroAccion> registros, 
                                           String concepto, String accion) {
        return registros.stream()
            .filter(r -> r.concepto().equals(concepto) && r.accion().equals(accion))
            .findFirst()
            .orElseThrow(() -> new AssertionError(
                "No se encontró " + concepto + "/" + accion));
    }
}
```

---

## 6. Catálogo de Conceptos (Publicación para Reutilización)

```java
// catalogo/ConceptoCatalogo.java
package com.example.conceptos.catalogo;

import java.lang.annotation.*;

/**
 * Metadatos para publicar un concepto en el catálogo.
 * 
 * 🏗️ ARQUITECTO: Define el esquema del catálogo.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ConceptoCatalogo {
    String id();                    // URI único: "com.example/Password/1.0"
    String[] dominios();            // ["autenticacion", "seguridad"]
    String[] dependencias();        // Conceptos requeridos
    String documentacion();         // URL a docs
}
```

```java
// catalogo/RegistroCatalogo.java
package com.example.conceptos.catalogo;

import com.example.conceptos.nucleo.concepto.Concepto;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Registro local de conceptos disponibles.
 * En producción sería un servicio externo (Maven repo, npm, etc.)
 */
@Component
public class RegistroCatalogo {
    
    private final Map<String, ConceptoInfo> conceptos = new HashMap<>();
    
    public void registrar(Class<?> conceptoClass) {
        var concepto = conceptoClass.getAnnotation(Concepto.class);
        var catalogo = conceptoClass.getAnnotation(ConceptoCatalogo.class);
        
        if (concepto != null) {
            String id = catalogo != null ? catalogo.id() : 
                concepto.nombre() + "/" + concepto.version();
            
            conceptos.put(id, new ConceptoInfo(
                id,
                concepto.nombre(),
                concepto.proposito(),
                concepto.version(),
                catalogo != null ? List.of(catalogo.dominios()) : List.of(),
                catalogo != null ? List.of(catalogo.dependencias()) : List.of(),
                conceptoClass
            ));
        }
    }
    
    public Optional<ConceptoInfo> buscar(String id) {
        return Optional.ofNullable(conceptos.get(id));
    }
    
    public List<ConceptoInfo> buscarPorDominio(String dominio) {
        return conceptos.values().stream()
            .filter(c -> c.dominios().contains(dominio))
            .toList();
    }
    
    public record ConceptoInfo(
        String id,
        String nombre,
        String proposito,
        String version,
        List<String> dominios,
        List<String> dependencias,
        Class<?> clase
    ) {}
}
```

### Ejemplo de Concepto Publicado

```java
// conceptos/password/PasswordConcepto.java (actualizado)
@Concepto(
    nombre = "Password",
    proposito = "autenticar usuarios mediante contraseña",
    version = "1.0"
)
@ConceptoCatalogo(
    id = "com.example/Password/1.0",
    dominios = {"autenticacion", "seguridad"},
    dependencias = {},
    documentacion = "https://docs.example.com/concepts/password"
)
public class PasswordConcepto {
}
```

---

## 7. Resumen: División de Responsabilidades

| Aspecto | 🏗️ Arquitecto | 🤖 IA | 👨‍💻 Desarrollador |
|---------|---------------|-------|-------------------|
| **DSL del Framework** | Define anotaciones, tipos sellados, motor | — | — |
| **Especificación Concepto** | Revisa y aprueba | Genera desde prompts | Solicita y ajusta |
| **Implementación Acciones** | Define patrón puro | Genera código | Revisa y prueba |
| **Adaptadores IO (JPA)** | Define interfaces | Puede generar impl | Implementa casos especiales |
| **Sincronizaciones** | Define patrones correctos | Genera desde spec | Revisa flujo y debugging |
| **Pruebas** | Define estrategia | Genera casos | Agrega edge cases |
| **Catálogo** | Define estructura | Indexa y busca | Publica y consume |

---

## 8. Cómo Evitar Compensaciones (El Problema del Paper)

El paper describe el problema donde:

```
❌ INCORRECTO:
1. Web/request → Usuario/registrar  (crea usuario)
2. Usuario/registrar → Password/establecer (FALLA por password inválido)
3. ¡Usuario ya existe! El siguiente intento falla.
```

**Solución implementada:**

```
✅ CORRECTO:
1. Web/request → Password/validar (valida PRIMERO)
2. SI Password/validar[éxito] → Usuario/registrar
3. SI Usuario/registrar[éxito] → Password/establecer
4. SI Usuario/registrar[éxito] → Perfil/crear
```

La clave está en las **sincronizaciones**:

```java
// Solo crear usuario SI password fue validado exitosamente
sync CrearUsuarioSiPasswordValido
when {
  Web/request[metodo: "registro"] => [...]
  Password/validar[] => []  // ← Requiere éxito previo
}
then {
  Usuario/registrar[...]
}
```

Esto garantiza que **nunca se crea un usuario si el password es inválido**, eliminando la necesidad de compensación (rollback).


## CONTEXTO

He leído el paper "Lo Que Ves Es Lo Que Hace: Un Patrón Estructural para Software Legible" (Onward! '25). El paper propone una arquitectura basada en:

1. **Conceptos**: Módulos independientes con estado propio y acciones que son funciones puras
2. **Sincronizaciones**: Reglas declarativas que conectan conceptos mediante cláusulas `when`, `where`, `then`
3. **Motor de sincronización**: Ejecuta acciones y dispara sincronizaciones en cascada
4. **Sintaxis basada en SPARQL/Turtle**: Para especificar sincronizaciones de forma declarativa

**REQUERIMIENTO CLAVE**: Necesito un mapeo bidireccional exhaustivo entre:
- **DSL SPARQL/Turtle** (como aparece en el paper)
- **DSL Java Fluido** (API builder para implementación)

Esto permitirá que la IA genere código Java desde especificaciones SPARQL y viceversa.

---

## PARTE 1: MAPEO EXHAUSTIVO DSL SPARQL ↔ DSL JAVA

### 1.1 Especificación de Conceptos

#### SPARQL/Turtle (Paper)
```turtle
concept Password [P, U]
purpose
  autenticar usuarios mediante contraseña

state
  passwords: set P
  user: P -> U
  hash: P -> string
  fechaCambio: P -> timestamp

actions
  validar [password: string] => [valid: boolean]
    verify password meets requirements
    return validation result
  validar [password: string] => [error: string]
    if password fails validation
    return the error description
  establecer [user: U; password: string] => [user: U]
    hash password and store for user
    return user reference

operational principle
  after establecer [user: x; password: "secret"]
    => [user: x]
  and validar [password: "secret"] => [valid: true]
  authenticate [user: x; password: "secret"]
    will succeed
```

#### DSL Java Fluido Equivalente
```java
@Concepto(nombre = "Password", proposito = "autenticar usuarios mediante contraseña")
public class PasswordConcepto {

    // Estado declarado con anotaciones
    @Estado(tipo = TipoEstado.CONJUNTO)
    public interface Passwords extends Set<UUID> {}
    
    @Estado(tipo = TipoEstado.RELACION)
    @Relacion(de = "P", a = "U")
    public interface UserRelacion {}
    
    @Estado(tipo = TipoEstado.RELACION)  
    @Relacion(de = "P", a = String.class)
    public interface HashRelacion {}
    
    // Especificación fluida del concepto
    public static ConceptoSpec especificacion() {
        return ConceptoSpec.builder()
            .nombre("Password")
            .proposito("autenticar usuarios mediante contraseña")
            .parametrosTipo("P", "U")
            .estado(e -> e
                .conjunto("passwords", "P")
                .relacion("user", "P", "U")
                .relacion("hash", "P", "String")
                .relacion("fechaCambio", "P", "Timestamp"))
            .accion(a -> a
                .nombre("validar")
                .entrada(p -> p.campo("password", String.class))
                .salidaExito(s -> s.campo("valid", Boolean.class))
                .salidaError(s -> s.campo("error", String.class))
                .descripcion("verify password meets requirements"))
            .accion(a -> a
                .nombre("establecer")
                .entrada(p -> p
                    .campo("user", "U")
                    .campo("password", String.class))
                .salidaExito(s -> s.campo("user", "U"))
                .descripcion("hash password and store for user"))
            .principioOperacional("""
                after establecer [user: x; password: "secret"] => [user: x]
                and validar [password: "secret"] => [valid: true]
                authenticate [user: x; password: "secret"] will succeed
                """)
            .build();
    }
}
```

---

### 1.2 Sincronizaciones - Cláusula WHEN

#### 1.2.1 Patrón Simple con Valor Fijo

**SPARQL**
```sparql
when {
  Web/request: [method: "registro"] => [request: ?request]
}
```

**Java Fluido**
```java
Sincronizacion.builder()
    .nombre("MiSync")
    .when(w -> w
        .patron("Web", "request")
        .entradaFija("method", "registro")
        .bindSalida("request", "request"))
```

#### 1.2.2 Patrón con Múltiples Campos de Entrada

**SPARQL**
```sparql
when {
  Web/request: [
    method: "registro" ;
    username: ?username ;
    email: ?email ;
    password: ?password ]
  => [request: ?request]
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Web", "request")
    .entradaFija("method", "registro")
    .bindEntrada("username", "username")
    .bindEntrada("email", "email")
    .bindEntrada("password", "password")
    .bindSalida("request", "request"))
```

#### 1.2.3 Patrón que Requiere Éxito

**SPARQL**
```sparql
when {
  Password/validar: [password: ?password]
  => [valid: true]
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Password", "validar")
    .bindEntrada("password", "password")
    .requiereExito()
    .salidaFija("valid", true))
```

#### 1.2.4 Patrón que Requiere Error

**SPARQL**
```sparql
when {
  Password/validar: []
  => [error: ?error; mensaje: ?mensaje]
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Password", "validar")
    .requiereError()
    .bindSalida("error", "error")
    .bindSalida("mensaje", "mensaje"))
```

#### 1.2.5 Múltiples Patrones (AND implícito)

**SPARQL**
```sparql
when {
  Web/request: [method: "registro"; password: ?password]
  => [request: ?request]
  
  Password/validar: [password: ?password]
  => [valid: true]
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Web", "request")
        .entradaFija("method", "registro")
        .bindEntrada("password", "password")
        .bindSalida("request", "request")
    .y()
    .patron("Password", "validar")
        .bindEntrada("password", "password")
        .requiereExito()
        .salidaFija("valid", true))
```

#### 1.2.6 Patrón con Salida Parcial (Cualquier Resultado)

**SPARQL**
```sparql
when {
  Usuario/registrar: [user: ?user]
  => []  # Sin importar éxito o error
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Usuario", "registrar")
    .bindEntrada("user", "user")
    .cualquierResultado())
```

#### 1.2.7 Patrón con Binding de Entrada y Salida del Mismo Campo

**SPARQL**
```sparql
when {
  Usuario/registrar: [user: ?user; nombre: ?nombre]
  => [user: ?user; email: ?email]
}
```

**Java Fluido**
```java
.when(w -> w
    .patron("Usuario", "registrar")
    .bindEntrada("user", "user")
    .bindEntrada("nombre", "nombre")
    .bindSalida("user", "user")      // Mismo nombre, confirma valor
    .bindSalida("email", "email"))
```

---

### 1.3 Sincronizaciones - Cláusula WHERE

#### 1.3.1 Consulta Simple a Estado de Concepto

**SPARQL**
```sparql
where {
  Usuario: { ?user nombre: ?nombre; email: ?email }
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
    .sujeto("user")
    .propiedad("nombre", "nombre")
    .propiedad("email", "email"))
```

#### 1.3.2 Consulta con Valor Fijo

**SPARQL**
```sparql
where {
  Usuario: { ?u email: "admin@example.com"; activo: true }
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
    .sujeto("u")
    .propiedadFija("email", "admin@example.com")
    .propiedadFija("activo", true))
```

#### 1.3.3 Consultas a Múltiples Conceptos (JOIN implícito)

**SPARQL**
```sparql
where {
  Usuario: { ?user nombre: ?nombre; email: ?email }
  Perfil: { ?user perfil: ?perfil. ?perfil bio: ?bio; imagen: ?imagen }
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
        .sujeto("user")
        .propiedad("nombre", "nombre")
        .propiedad("email", "email")
    .y()
    .consultarConcepto("Perfil")
        .sujeto("user")
        .propiedad("perfil", "perfil")
    .y()
    .consultarConcepto("Perfil")
        .sujeto("perfil")
        .propiedad("bio", "bio")
        .propiedad("imagen", "imagen"))
```

**Java Fluido Alternativo (más conciso)**
```java
.where(w -> w
    .join()
        .concepto("Usuario", "user", u -> u
            .prop("nombre", "nombre")
            .prop("email", "email"))
        .concepto("Perfil", "user", p -> p
            .prop("perfil", "perfil"))
        .concepto("Perfil", "perfil", p -> p
            .prop("bio", "bio")
            .prop("imagen", "imagen")))
```

#### 1.3.4 OPTIONAL (Datos Opcionales)

**SPARQL**
```sparql
where {
  Usuario: { ?user nombre: ?nombre }
  OPTIONAL {
    Perfil: { ?user perfil: ?perfil. ?perfil bio: ?bio }
  }
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
        .sujeto("user")
        .propiedad("nombre", "nombre")
    .opcional(o -> o
        .consultarConcepto("Perfil")
            .sujeto("user")
            .propiedad("perfil", "perfil")
        .y()
        .consultarConcepto("Perfil")
            .sujeto("perfil")
            .propiedad("bio", "bio")))
```

#### 1.3.5 FILTER (Condiciones)

**SPARQL**
```sparql
where {
  Email: { ?email intentos: ?intentos }
  FILTER(?intentos < 3)
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Email")
        .sujeto("email")
        .propiedad("intentos", "intentos")
    .filtro(f -> f.variable("intentos").menorQue(3)))
```

#### 1.3.6 Múltiples FILTER con Operadores

**SPARQL**
```sparql
where {
  Sesion: { ?sesion fechaExpiracion: ?exp; activa: ?activa }
  FILTER(?exp > NOW())
  FILTER(?activa = true)
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Sesion")
        .sujeto("sesion")
        .propiedad("fechaExpiracion", "exp")
        .propiedad("activa", "activa")
    .filtro(f -> f.variable("exp").mayorQue(Funcion.NOW))
    .filtro(f -> f.variable("activa").igualA(true)))
```

#### 1.3.7 FILTER con Operadores Lógicos

**SPARQL**
```sparql
where {
  Usuario: { ?u activo: ?activo; email: ?email }
  FILTER(?activo = true && CONTAINS(?email, "@empresa.com"))
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
        .sujeto("u")
        .propiedad("activo", "activo")
        .propiedad("email", "email")
    .filtro(f -> f
        .variable("activo").igualA(true)
        .y()
        .funcion("CONTAINS", "email", "@empresa.com")))
```

#### 1.3.8 BIND (Crear Variables)

**SPARQL**
```sparql
where {
  BIND(UUID() as ?userId)
  BIND(NOW() as ?timestamp)
}
```

**Java Fluido**
```java
.where(w -> w
    .bind(Funcion.UUID, "userId")
    .bind(Funcion.NOW, "timestamp"))
```

#### 1.3.9 BIND con Expresiones

**SPARQL**
```sparql
where {
  Usuario: { ?u nombre: ?nombre }
  BIND(CONCAT("Hola, ", ?nombre) as ?saludo)
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
        .sujeto("u")
        .propiedad("nombre", "nombre")
    .bind(b -> b
        .funcion("CONCAT")
        .argumento("Hola, ")
        .variable("nombre")
        .como("saludo")))
```

#### 1.3.10 COALESCE (Valor por Defecto)

**SPARQL**
```sparql
where {
  OPTIONAL { Tag: { ?article tag: ?tag } }
  BIND(COALESCE(?tag, rdf:nil) as ?tagList)
}
```

**Java Fluido**
```java
.where(w -> w
    .opcional(o -> o
        .consultarConcepto("Tag")
            .sujeto("article")
            .propiedad("tag", "tag"))
    .coalesce("tag", Valor.NIL, "tagList"))
```

#### 1.3.11 Agregaciones

**SPARQL**
```sparql
where {
  Favorite: { ?article count: ?count }
  BIND(?article AS ?_eachthen)
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Favorite")
        .sujeto("article")
        .propiedad("count", "count")
    .agruparPor("article"))
```

#### 1.3.12 COUNT y Otras Funciones de Agregación

**SPARQL**
```sparql
where {
  Sesion: { ?s usuario: ?user; activa: true }
  BIND(COUNT(?s) as ?sesionesActivas)
}
GROUP BY ?user
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Sesion")
        .sujeto("s")
        .propiedad("usuario", "user")
        .propiedadFija("activa", true)
    .contar("s", "sesionesActivas")
    .agruparPor("user"))
```

#### 1.3.13 NOT EXISTS (Negación)

**SPARQL**
```sparql
where {
  Usuario: { ?u email: ?email }
  FILTER NOT EXISTS {
    Password: { ?p user: ?u }
  }
}
```

**Java Fluido**
```java
.where(w -> w
    .consultarConcepto("Usuario")
        .sujeto("u")
        .propiedad("email", "email")
    .noExiste(n -> n
        .consultarConcepto("Password")
            .sujeto("p")
            .propiedad("user", "u")))
```

#### 1.3.14 UNION (Alternativas)

**SPARQL**
```sparql
where {
  {
    Usuario: { ?u rol: "admin" }
  } UNION {
    Usuario: { ?u rol: "superuser" }
  }
}
```

**Java Fluido**
```java
.where(w -> w
    .union()
        .alternativa(a -> a
            .consultarConcepto("Usuario")
                .sujeto("u")
                .propiedadFija("rol", "admin"))
        .alternativa(a -> a
            .consultarConcepto("Usuario")
                .sujeto("u")
                .propiedadFija("rol", "superuser")))
```

---

### 1.4 Sincronizaciones - Cláusula THEN

#### 1.4.1 Invocación Simple

**SPARQL**
```sparql
then {
  Password/validar: [password: ?password]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Password", "validar")
    .argumento("password", Binding.de("password")))
```

#### 1.4.2 Invocación con Múltiples Argumentos

**SPARQL**
```sparql
then {
  Usuario/registrar: [
    user: ?userId ;
    nombre: ?username ;
    email: ?email ]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Usuario", "registrar")
    .argumento("user", Binding.de("userId"))
    .argumento("nombre", Binding.de("username"))
    .argumento("email", Binding.de("email")))
```

#### 1.4.3 Invocación con Valores Fijos y Variables

**SPARQL**
```sparql
then {
  Web/responder: [
    requestId: ?requestId ;
    codigo: 201 ;
    mensaje: "Usuario creado" ]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Web", "responder")
    .argumento("requestId", Binding.de("requestId"))
    .argumentoFijo("codigo", 201)
    .argumentoFijo("mensaje", "Usuario creado"))
```

#### 1.4.4 Múltiples Invocaciones

**SPARQL**
```sparql
then {
  Password/establecer: [user: ?user; password: ?password]
  Perfil/crear: [user: ?user]
  Auditoria/registrar: [usuario: ?user; accion: "registro"]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Password", "establecer")
        .argumento("user", Binding.de("user"))
        .argumento("password", Binding.de("password"))
    .e()
    .invocar("Perfil", "crear")
        .argumento("user", Binding.de("user"))
    .e()
    .invocar("Auditoria", "registrar")
        .argumento("usuario", Binding.de("user"))
        .argumentoFijo("accion", "registro"))
```

#### 1.4.5 Argumentos Anidados (Objetos)

**SPARQL**
```sparql
then {
  Web/responder: [
    request: ?request ;
    codigo: 200 ;
    body: [
      user: [
        id: ?userId ;
        username: ?nombre ;
        email: ?email ] ;
      token: ?token ] ]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Web", "responder")
    .argumento("request", Binding.de("request"))
    .argumentoFijo("codigo", 200)
    .argumentoObjeto("body", body -> body
        .objeto("user", user -> user
            .campo("id", Binding.de("userId"))
            .campo("username", Binding.de("nombre"))
            .campo("email", Binding.de("email")))
        .campo("token", Binding.de("token"))))
```

#### 1.4.6 Argumentos con Lista

**SPARQL**
```sparql
then {
  Web/responder: [
    body: [
      article: [
        tagList: ?tags ] ] ]
}
```

**Java Fluido**
```java
.then(t -> t
    .invocar("Web", "responder")
    .argumentoObjeto("body", body -> body
        .objeto("article", article -> article
            .lista("tagList", Binding.de("tags")))))
```

#### 1.4.7 Invocación Condicional (con Variable de Control)

**SPARQL**
```sparql
then {
  # Solo si ?enviarEmail = true
  Email/encolar: [destinatario: ?email; plantilla: "bienvenida"]
}
```

**Java Fluido**
```java
.then(t -> t
    .siVariable("enviarEmail").esTrue()
    .invocar("Email", "encolar")
        .argumento("destinatario", Binding.de("email"))
        .argumentoFijo("plantilla", "bienvenida"))
```

---

### 1.5 Sincronización Completa - Ejemplos

#### Ejemplo 1: Registro Simple

**SPARQL**
```sparql
sync ValidarPasswordRegistro
when {
  Web/request: [
    method: "registro" ;
    password: ?password ]
  => [request: ?request]
}
then {
  Password/validar: [password: ?password]
}
```

**Java Fluido**
```java
Sincronizacion.builder()
    .id(UUID.randomUUID())
    .nombre("ValidarPasswordRegistro")
    .when(w -> w
        .patron("Web", "request")
            .entradaFija("method", "registro")
            .bindEntrada("password", "password")
            .bindSalida("request", "request"))
    .then(t -> t
        .invocar("Password", "validar")
            .argumento("password", Binding.de("password")))
    .build();
```

#### Ejemplo 2: Con WHERE y Múltiples Conceptos

**SPARQL**
sync NotificarCambioPassword
when {
  Password/cambiar: [user: ?user]
  => [user: ?user]
}
where {
  Usuario: { ?user email: ?email; nombre: ?nombre }
}
then {
  Email/encolar: [
    destinatario: ?email ;
    plantilla: "password_cambiado" ;
    datos: [nombre: ?nombre] ]
}
```

**Java Fluido**
```java
Sincronizacion.builder()
    .id(UUID.randomUUID())
    .nombre("NotificarCambioPassword")
    .when(w -> w
        .patron("Password", "cambiar")
            .bindEntrada("user", "user")
            .requiereExito()
            .bindSalida("user", "user"))
    .where(w -> w
        .consultarConcepto("Usuario")
            .sujeto("user")
            .propiedad("email", "email")
            .propiedad("nombre", "nombre"))
    .then(t -> t
        .invocar("Email", "encolar")
            .argumento("destinatario", Binding.de("email"))
            .argumentoFijo("plantilla", "password_cambiado")
            .argumentoObjeto("datos", d -> d
                .campo("nombre", Binding.de("nombre"))))
    .build();
```

#### Ejemplo 3: Múltiples WHEN con OPTIONAL y FILTER

**SPARQL**
```sparql
sync FormatearArticuloConDetalles
when {
  Web/request: [method: "get_article"]
  => [request: ?request]
  
  Article/obtener: [slug: ?slug]
  => [article: ?article]
}
where {
  Article: {
    ?article
      title: ?title ;
      description: ?desc ;
      body: ?body ;
      author: ?author ;
      createdAt: ?createdAt
  }
  Usuario: { ?author nombre: ?authorName }
  Perfil: {
    ?author perfil: ?profile .
    ?profile bio: ?bio ; imagen: ?image
  }
  OPTIONAL {
    Tag: { ?article tag: ?tag }
  }
  OPTIONAL {
    Favorite: { ?article count: ?favCount }
  }
  BIND(COALESCE(?favCount, 0) as ?favoriteCount)
  BIND(?article AS ?_eachthen)
}
then {
  Web/responder: [
    request: ?request ;
    codigo: 200 ;
    body: [
      article: [
        slug: ?slug ;
        title: ?title ;
        description: ?desc ;
        body: ?body ;
        tagList: ?tag ;
        createdAt: ?createdAt ;
        favoritesCount: ?favoriteCount ;
        author: [
          username: ?authorName ;
          bio: ?bio ;
          image: ?image ] ] ] ]
}
```

**Java Fluido**
```java
Sincronizacion.builder()
    .id(UUID.randomUUID())
    .nombre("FormatearArticuloConDetalles")
    .when(w -> w
        .patron("Web", "request")
            .entradaFija("method", "get_article")
            .bindSalida("request", "request")
        .y()
        .patron("Article", "obtener")
            .bindEntrada("slug", "slug")
            .requiereExito()
            .bindSalida("article", "article"))
    .where(w -> w
        .consultarConcepto("Article")
            .sujeto("article")
            .propiedad("title", "title")
            .propiedad("description", "desc")
            .propiedad("body", "body")
            .propiedad("author", "author")
            .propiedad("createdAt", "createdAt")
        .y()
        .consultarConcepto("Usuario")
            .sujeto("author")
            .propiedad("nombre", "authorName")
        .y()
        .consultarConcepto("Perfil")
            .sujeto("author")
            .propiedad("perfil", "profile")
        .y()
        .consultarConcepto("Perfil")
            .sujeto("profile")
            .propiedad("bio", "bio")
            .propiedad("imagen", "image")
        .opcional(o -> o
            .consultarConcepto("Tag")
                .sujeto("article")
                .propiedad("tag", "tag"))
        .opcional(o -> o
            .consultarConcepto("Favorite")
                .sujeto("article")
                .propiedad("count", "favCount"))
        .coalesce("favCount", 0, "favoriteCount")
        .agruparPor("article"))
    .then(t -> t
        .invocar("Web", "responder")
            .argumento("request", Binding.de("request"))
            .argumentoFijo("codigo", 200)
            .argumentoObjeto("body", body -> body
                .objeto("article", article -> article
                    .campo("slug", Binding.de("slug"))
                    .campo("title", Binding.de("title"))
                    .campo("description", Binding.de("desc"))
                    .campo("body", Binding.de("body"))
                    .lista("tagList", Binding.de("tag"))
                    .campo("createdAt", Binding.de("createdAt"))
                    .campo("favoritesCount", Binding.de("favoriteCount"))
                    .objeto("author", author -> author
                        .campo("username", Binding.de("authorName"))
                        .campo("bio", Binding.de("bio"))
                        .campo("image", Binding.de("image"))))))
    .build();
```

---

## PARTE 2: DEFINICIÓN DEL DSL JAVA (INTERFACES Y BUILDERS)

### 2.1 Interfaz Principal de Sincronización

```java
// nucleo/dsl/Sincronizacion.java
package com.example.conceptos.nucleo.dsl;

import java.util.*;

public interface Sincronizacion {
    UUID id();
    String nombre();
    ClausulaWhen when();
    ClausulaWhere where();
    ClausulaThen then();
    
    static SincronizacionBuilder builder() {
        return new SincronizacionBuilder();
    }
}
```

### 2.2 Builder de Sincronización

```java
// nucleo/dsl/SincronizacionBuilder.java
package com.example.conceptos.nucleo.dsl;

import java.util.*;
import java.util.function.Function;

public class SincronizacionBuilder {
    private UUID id;
    private String nombre;
    private ClausulaWhen when;
    private ClausulaWhere where = ClausulaWhere.vacia();
    private ClausulaThen then;
    
    public SincronizacionBuilder id(UUID id) {
        this.id = id;
        return this;
    }
    
    public SincronizacionBuilder nombre(String nombre) {
        this.nombre = nombre;
        return this;
    }
    
    public SincronizacionBuilder when(Function<WhenBuilder, WhenBuilder> fn) {
        this.when = fn.apply(new WhenBuilder()).build();
        return this;
    }
    
    public SincronizacionBuilder where(Function<WhereBuilder, WhereBuilder> fn) {
        this.where = fn.apply(new WhereBuilder()).build();
        return this;
    }
    
    public SincronizacionBuilder then(Function<ThenBuilder, ThenBuilder> fn) {
        this.then = fn.apply(new ThenBuilder()).build();
        return this;
    }
    
    public Sincronizacion build() {
        Objects.requireNonNull(nombre, "nombre es requerido");
        Objects.requireNonNull(when, "cláusula when es requerida");
        Objects.requireNonNull(then, "cláusula then es requerida");
        
        if (id == null) id = UUID.randomUUID();
        
        return new SincronizacionImpl(id, nombre, when, where, then);
    }
}
```

### 2.3 Builder de WHEN

```java
// nucleo/dsl/WhenBuilder.java
package com.example.conceptos.nucleo.dsl;

import java.util.*;

public class WhenBuilder {
    private final List<PatronAccion> patrones = new ArrayList<>();
    private PatronBuilder patronActual;
    
    public PatronBuilder patron(String concepto, String accion) {
        if (patronActual != null) {
            patrones.add(patronActual.build());
        }
        patronActual = new PatronBuilder(this, concepto, accion);
        return patronActual;
    }
    
    public WhenBuilder y() {
        if (patronActual != null) {
            patrones.add(patronActual.build());
            patronActual = null;
        }
        return this;
    }
    
    ClausulaWhen build() {
        if (patronActual != null) {
            patrones.add(patronActual.build());
        }
        return new ClausulaWhen(List.copyOf(patrones));
    }
    
    // Builder interno para patrón
    public static class PatronBuilder {
        private final WhenBuilder parent;
        private final String concepto;
        private final String accion;
        private final Map<String, Object> entradaFija = new HashMap<>();
        private final Map<String, String> bindingsEntrada = new HashMap<>();
        private final Map<String, Object> salidaFija = new HashMap<>();
        private final Map<String, String> bindingsSalida = new HashMap<>();
        private Boolean requiereExito = null; // null = cualquiera
        
        PatronBuilder(WhenBuilder parent, String concepto, String accion) {
            this.parent = parent;
            this.concepto = concepto;
            this.accion = accion;
        }
        
        public PatronBuilder entradaFija(String campo, Object valor) {
            this.entradaFija.put(campo, valor);
            return this;
        }
        
        public PatronBuilder bindEntrada(String campo, String variable) {
            this.bindingsEntrada.put(campo, variable);
            return this;
        }
        
        public PatronBuilder salidaFija(String campo, Object valor) {
            this.salidaFija.put(campo, valor);
            return this;
        }
        
        public PatronBuilder bindSalida(String campo, String variable) {
            this.bindingsSalida.put(campo, variable);
            return this;
        }
        
        public PatronBuilder requiereExito() {
            this.requiereExito = true;
            return this;
        }
        
        public PatronBuilder requiereError() {
            this.requiereExito = false;
            return this;
        }
        
        public PatronBuilder cualquierResultado() {
            this.requiereExito = null;
            return this;
        }
        
        public WhenBuilder y() {
            return parent.y();
        }
        
        PatronAccion build() {
            return new PatronAccion(
                concepto, accion,
                Map.copyOf(entradaFija),
                Map.copyOf(bindingsEntrada),
                Map.copyOf(salidaFija),
                Map.copyOf(bindingsSalida),
                requiereExito
            );
        }
    }
}
```

### 2.4 Builder de WHERE

```java
// nucleo/dsl/WhereBuilder.java
package com.example.conceptos.nucleo.dsl;

import java.util.*;
import java.util.function.Function;

public class WhereBuilder {
    private final List<ConsultaConcepto> consultas = new ArrayList<>();
    private final List<Filtro> filtros = new ArrayList<>();
    private final List<BindExpresion> binds = new ArrayList<>();
    private final List<ConsultaConcepto> opcionales = new ArrayList<>();
    private String agruparPor = null;
    
    // ========== Consultas a Conceptos ==========
    
    public ConsultaBuilder consultarConcepto(String concepto) {
        return new ConsultaBuilder(this, concepto, false);
    }
    
    public WhereBuilder y() {
        return this;
    }
    
    // ========== OPTIONAL ==========
    
    public WhereBuilder opcional(Function<WhereBuilder, WhereBuilder> fn) {
        WhereBuilder inner = fn.apply(new WhereBuilder());
        this.opcionales.addAll(inner.consultas);
        return this;
    }
    
    // ========== FILTER ==========
    
    public FiltroBuilder filtro(Function<FiltroBuilder, FiltroBuilder> fn) {
        FiltroBuilder fb = fn.apply(new FiltroBuilder());
        this.filtros.add(fb.build());
        return this;
    }
    
    // ========== BIND ==========
    
    public WhereBuilder bind(Funcion funcion, String comoVariable) {
        this.binds.add(new BindExpresion(funcion, List.of(), comoVariable));
        return this;
    }
    
    public BindBuilder bind(Function<BindBuilder, BindBuilder> fn) {
        BindBuilder bb = fn.apply(new BindBuilder());
        this.binds.add(bb.build());
        return this;
    }
    
    // ========== COALESCE ==========
    
    public WhereBuilder coalesce(String variable, Object valorDefecto, String comoVariable) {
        this.binds.add(new BindExpresion(
            Funcion.COALESCE, 
            List.of(new Argumento.Variable(variable), new Argumento.Literal(valorDefecto)),
            comoVariable
        ));
        return this;
    }
    
    // ========== NOT EXISTS ==========
    
    public WhereBuilder noExiste(Function<WhereBuilder, WhereBuilder> fn) {
        WhereBuilder inner = fn.apply(new WhereBuilder());
        this.filtros.add(new Filtro.NotExists(inner.build()));
        return this;
    }
    
    // ========== UNION ==========
    
    public UnionBuilder union() {
        return new UnionBuilder(this);
    }
    
    // ========== Agregaciones ==========
    
    public WhereBuilder contar(String variable, String comoVariable) {
        this.binds.add(new BindExpresion(
            Funcion.COUNT,
            List.of(new Argumento.Variable(variable)),
            comoVariable
        ));
        return this;
    }
    
    public WhereBuilder agruparPor(String variable) {
        this.agruparPor = variable;
        return this;
    }
    
    // ========== Build ==========
    
    ClausulaWhere build() {
        return new ClausulaWhere(
            List.copyOf(consultas),
            List.copyOf(opcionales),
            List.copyOf(filtros),
            List.copyOf(binds),
            agruparPor
        );
    }
    
    void agregarConsulta(ConsultaConcepto consulta) {
        this.consultas.add(consulta);
    }
    
    // ========== Builder interno: Consulta ==========
    
    public static class ConsultaBuilder {
        private final WhereBuilder parent;
        private final String concepto;
        private final boolean esOpcional;
        private String sujeto;
        private final Map<String, String> propiedadesVariable = new HashMap<>();
        private final Map<String, Object> propiedadesFijas = new HashMap<>();
        
        ConsultaBuilder(WhereBuilder parent, String concepto, boolean esOpcional) {
            this.parent = parent;
            this.concepto = concepto;
            this.esOpcional = esOpcional;
        }
        
        public ConsultaBuilder sujeto(String variable) {
            this.sujeto = variable;
            return this;
        }
        
        public ConsultaBuilder propiedad(String propiedad, String variable) {
            this.propiedadesVariable.put(propiedad, variable);
            return this;
        }
        
        public ConsultaBuilder propiedadFija(String propiedad, Object valor) {
            this.propiedadesFijas.put(propiedad, valor);
            return this;
        }
        
        // Alias corto
        public ConsultaBuilder prop(String propiedad, String variable) {
            return propiedad(propiedad, variable);
        }
        
        public WhereBuilder y() {
            parent.agregarConsulta(build());
            return parent;
        }
        
        ConsultaConcepto build() {
            return new ConsultaConcepto(
                concepto, sujeto,
                Map.copyOf(propiedadesVariable),
                Map.copyOf(propiedadesFijas),
                esOpcional
            );
        }
    }
    
    // ========== Builder interno: Filtro ==========
    
    public static class FiltroBuilder {
        private String variable;
        private Operador operador;
        private Object valor;
        private FiltroBuilder siguiente;
        private Conector conector;
        
        public FiltroBuilder variable(String variable) {
            this.variable = variable;
            return this;
        }
        
        public FiltroBuilder igualA(Object valor) {
            this.operador = Operador.IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder noIgualA(Object valor) {
            this.operador = Operador.NO_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder mayorQue(Object valor) {
            this.operador = Operador.MAYOR;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder menorQue(Object valor) {
            this.operador = Operador.MENOR;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder mayorOIgualQue(Object valor) {
            this.operador = Operador.MAYOR_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder menorOIgualQue(Object valor) {
            this.operador = Operador.MENOR_IGUAL;
            this.valor = valor;
            return this;
        }
        
        public FiltroBuilder funcion(String funcion, String variable, Object argumento) {
            this.operador = Operador.FUNCION;
            this.valor = new FuncionFiltro(funcion, variable, argumento);
            return this;
        }
        
        public FiltroBuilder y() {
            this.conector = Conector.AND;
            this.siguiente = new FiltroBuilder();
            return siguiente;
        }
        
        public FiltroBuilder o() {
            this.conector = Conector.OR;
            this.siguiente = new FiltroBuilder();
            return siguiente;
        }
        
        Filtro build() {
            Filtro.Simple simple = new Filtro.Simple(variable, operador, valor);
            if (siguiente != null && conector != null) {
                return new Filtro.Compuesto(simple, conector, siguiente.build());
            }
            return simple;
        }
    }
    
    // ========== Builder interno: Bind ==========
    
    public static class BindBuilder {
        private Funcion funcion;
        private final List<Argumento> argumentos = new ArrayList<>();
        private String comoVariable;
        
        public BindBuilder funcion(String nombre) {
            this.funcion = Funcion.valueOf(nombre.toUpperCase());
            return this;
        }
        
        public BindBuilder funcion(Funcion funcion) {
            this.funcion = funcion;
            return this;
        }
        
        public BindBuilder argumento(Object literal) {
            this.argumentos.add(new Argumento.Literal(literal));
            return this;
        }
        
        public BindBuilder variable(String variable) {
            this.argumentos.add(new Argumento.Variable(variable));
            return this;
        }
        
        public BindBuilder como(String variable) {
            this.comoVariable = variable;
            return this;
        }
        
        BindExpresion build() {
            return new BindExpresion(funcion, List.copyOf(argumentos), comoVariable);
        }
    }
    
    // ========== Builder interno: Union ==========
    
    public static class UnionBuilder {
        private final WhereBuilder parent;
        private final List<ClausulaWhere> alternativas = new ArrayList<>();
        
        UnionBuilder(WhereBuilder parent) {
            this.parent = parent;
        }
        
        public UnionBuilder alternativa(Function<WhereBuilder, WhereBuilder> fn) {
            WhereBuilder inner = fn.apply(new WhereBuilder());
            alternativas.add(inner.build());
            return this;
        }
        
        public WhereBuilder fin() {
            // Agregar la unión como un tipo especial
            parent.filtros.add(new Filtro.Union(List.copyOf(alternativas)));
            return parent;
        }
    }
}
```

### 2.5 Builder de THEN

```java
// nucleo/dsl/ThenBuilder.java
package com.example.conceptos.nucleo.dsl;

import java.util.*;
import java.util.function.Function;

public class ThenBuilder {
    private final List<Invocacion> invocaciones = new ArrayList<>();
    private InvocacionBuilder invocacionActual;
    
    public InvocacionBuilder invocar(String concepto, String accion) {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
        }
        invocacionActual = new InvocacionBuilder(this, concepto, accion);
        return invocacionActual;
    }
    
    public ThenBuilder e() {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
            invocacionActual = null;
        }
        return this;
    }
    
    // Invocación condicional
    public CondicionBuilder siVariable(String variable) {
        return new CondicionBuilder(this, variable);
    }
    
    ClausulaThen build() {
        if (invocacionActual != null) {
            invocaciones.add(invocacionActual.build());
        }
        return new ClausulaThen(List.copyOf(invocaciones));
    }
    
    // ========== Builder interno: Invocación ==========
    
    public static class InvocacionBuilder {
        private final ThenBuilder parent;
        private final String concepto;
        private final String accion;
        private final Map<String, ValorArgumento> argumentos = new LinkedHashMap<>();
        private Condicion condicion;
        
        InvocacionBuilder(ThenBuilder parent, String concepto, String accion) {
            this.parent = parent;
            this.concepto = concepto;
            this.accion = accion;
        }
        
        public InvocacionBuilder argumento(String nombre, Binding binding) {
            this.argumentos.put(nombre, new ValorArgumento.DeBinding(binding));
            return this;
        }
        
        public InvocacionBuilder argumentoFijo(String nombre, Object valor) {
            this.argumentos.put(nombre, new ValorArgumento.Literal(valor));
            return this;
        }
        
        public InvocacionBuilder argumentoObjeto(String nombre, Function<ObjetoBuilder, ObjetoBuilder> fn) {
            ObjetoBuilder ob = fn.apply(new ObjetoBuilder());
            this.argumentos.put(nombre, new ValorArgumento.Objeto(ob.build()));
            return this;
        }
        
        public ThenBuilder e() {
            return parent.e();
        }
        
        void setCondicion(Condicion condicion) {
            this.condicion = condicion;
        }
        
        Invocacion build() {
            return new Invocacion(concepto, accion, Map.copyOf(argumentos), condicion);
        }
    }
    
    // ========== Builder interno: Objeto anidado ==========
    
    public static class ObjetoBuilder {
        private final Map<String, ValorArgumento> campos = new LinkedHashMap<>();
        
        public ObjetoBuilder campo(String nombre, Binding binding) {
            this.campos.put(nombre, new ValorArgumento.DeBinding(binding));
            return this;
        }
        
        public ObjetoBuilder campoFijo(String nombre, Object valor) {
            this.campos.put(nombre, new ValorArgumento.Literal(valor));
            return this;
        }
        
        public ObjetoBuilder objeto(String nombre, Function<ObjetoBuilder, ObjetoBuilder> fn) {
            ObjetoBuilder inner = fn.apply(new ObjetoBuilder());
            this.campos.put(nombre, new ValorArgumento.Objeto(inner.build()));
            return this;
        }
        
        public ObjetoBuilder lista(String nombre, Binding binding) {
            this.campos.put(nombre, new ValorArgumento.Lista(binding));
            return this;
        }
        
        Map<String, ValorArgumento> build() {
            return Map.copyOf(campos);
        }
    }
    
    // ========== Builder interno: Condición ==========
    
    public static class CondicionBuilder {
        private final ThenBuilder parent;
        private final String variable;
        
        CondicionBuilder(ThenBuilder parent, String variable) {
            this.parent = parent;
            this.variable = variable;
        }
        
        public InvocacionBuilder esTrue() {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                ib.setCondicion(new Condicion(variable, Operador.IGUAL, true));
            }
            return ib;
        }
        
        public InvocacionBuilder esFalse() {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                ib.setCondicion(new Condicion(variable, Operador.IGUAL, false));
            }
            return ib;
        }
        
        public InvocacionBuilder esIgualA(Object valor) {
            InvocacionBuilder ib = parent.invocacionActual;
            if (ib != null) {
                ib.setCondicion(new Condicion(variable, Operador.IGUAL, valor));
            }
            return ib;
        }
    }
}
```

### 2.6 Tipos de Soporte

```java
// nucleo/dsl/tipos/Binding.java
package com.example.conceptos.nucleo.dsl.tipos;

public record Binding(String variable) {
    public static Binding de(String variable) {
        return new Binding(variable);
    }
}

// nucleo/dsl/tipos/Funcion.java
public enum Funcion {
    UUID, NOW, CONCAT, COALESCE, COUNT, SUM, AVG, MIN, MAX, 
    STRLEN, SUBSTR, UCASE, LCASE, CONTAINS, STRSTARTS, STRENDS,
    YEAR, MONTH, DAY, HOURS, MINUTES, SECONDS
}

// nucleo/dsl/tipos/Operador.java
public enum Operador {
    IGUAL, NO_IGUAL, MAYOR, MENOR, MAYOR_IGUAL, MENOR_IGUAL, FUNCION
}

// nucleo/dsl/tipos/Conector.java
public enum Conector {
    AND, OR
}

// nucleo/dsl/tipos/Argumento.java
public sealed interface Argumento {
    record Variable(String nombre) implements Argumento {}
    record Literal(Object valor) implements Argumento {}
}

// nucleo/dsl/tipos/ValorArgumento.java
public sealed interface ValorArgumento {
    record DeBinding(Binding binding) implements ValorArgumento {}
    record Literal(Object valor) implements ValorArgumento {}
    record Objeto(Map<String, ValorArgumento> campos) implements ValorArgumento {}
    record Lista(Binding binding) implements ValorArgumento {}
}

// nucleo/dsl/tipos/Filtro.java
public sealed interface Filtro {
    record Simple(String variable, Operador operador, Object valor) implements Filtro {}
    record Compuesto(Filtro izquierda, Conector conector, Filtro derecha) implements Filtro {}
    record NotExists(ClausulaWhere subConsulta) implements Filtro {}
    record Union(List<ClausulaWhere> alternativas) implements Filtro {}
}

// nucleo/dsl/tipos/Condicion.java
public record Condicion(String variable, Operador operador, Object valor) {}

// nucleo/dsl/tipos/BindExpresion.java
public record BindExpresion(Funcion funcion, List<Argumento> argumentos, String comoVariable) {}

// nucleo/dsl/tipos/PatronAccion.java
public record PatronAccion(
    String concepto,
    String accion,
    Map<String, Object> entradaFija,
    Map<String, String> bindingsEntrada,
    Map<String, Object> salidaFija,
    Map<String, String> bindingsSalida,
    Boolean requiereExito
) {}

// nucleo/dsl/tipos/ConsultaConcepto.java
public record ConsultaConcepto(
    String concepto,
    String sujeto,
    Map<String, String> propiedadesVariable,
    Map<String, Object> propiedadesFijas,
    boolean esOpcional
) {}

// nucleo/dsl/tipos/Invocacion.java
public record Invocacion(
    String concepto,
    String accion,
    Map<String, ValorArgumento> argumentos,
    Condicion condicion
) {}

// nucleo/dsl/tipos/ClausulaWhen.java
public record ClausulaWhen(List<PatronAccion> patrones) {}

// nucleo/dsl/tipos/ClausulaWhere.java
public record ClausulaWhere(
    List<ConsultaConcepto> consultas,
    List<ConsultaConcepto> opcionales,
    List<Filtro> filtros,
    List<BindExpresion> binds,
    String agruparPor
) {
    public static ClausulaWhere vacia() {
        return new ClausulaWhere(List.of(), List.of(), List.of(), List.of(), null);
    }
}

// nucleo/dsl/tipos/ClausulaThen.java
public record ClausulaThen(List<Invocacion> invocaciones) {}
```

---

## PARTE 3: TRADUCTOR BIDIRECCIONAL SPARQL ↔ JAVA

### 3.1 Parseador SPARQL → Java

```java
// nucleo/traductor/SparqlParser.java
package com.example.conceptos.nucleo.traductor;

import com.example.conceptos.nucleo.dsl.*;
import java.util.regex.*;

/**
 * Parsea especificaciones SPARQL/Turtle del paper a objetos Java.
 * 
 * 🏗️ ARQUITECTO: Implementa este parser.
 * 🤖 IA: Lo usa para convertir specs en código ejecutable.
 */
public class SparqlParser {
    
    public Sincronizacion parsear(String sparql) {
        SincronizacionBuilder builder = Sincronizacion.builder();
        
        // Extraer nombre
        String nombre = extraerNombre(sparql);
        builder.nombre(nombre);
        
        // Extraer y parsear WHEN
        String whenBlock = extraerBloque(sparql, "when");
        builder.when(w -> parsearWhen(w, whenBlock));
        
        // Extraer y parsear WHERE (opcional)
        String whereBlock = extraerBloque(sparql, "where");
        if (whereBlock != null) {
            builder.where(w -> parsearWhere(w, whereBlock));
        }
        
        // Extraer y parsear THEN
        String thenBlock = extraerBloque(sparql, "then");
        builder.then(t -> parsearThen(t, thenBlock));
        
        return builder.build();
    }
    
    private WhenBuilder parsearWhen(WhenBuilder builder, String block) {
        // Parsear patrones de acción
        Pattern patronPattern = Pattern.compile(
            "(\\w+)/(\\w+):\\s*\\[([^\\]]*)]\\s*=>\\s*\\[([^\\]]*)]"
        );
        Matcher m = patronPattern.matcher(block);
        
        while (m.find()) {
            String concepto = m.group(1);
            String accion = m.group(2);
            String entrada = m.group(3);
            String salida = m.group(4);
            
            builder.patron(concepto, accion);
            parsearCampos(builder, entrada, true);
            parsearCampos(builder, salida, false);
        }
        
        return builder;
    }
    
    private void parsearCampos(WhenBuilder builder, String campos, boolean esEntrada) {
        // Parsear campos como "method: \"registro\"" o "password: ?password"
        Pattern campoPattern = Pattern.compile(
            "(\\w+):\\s*(?:\"([^\"]+)\"|\\?(\\w+)|(true|false|\\d+))"
        );
        Matcher m = campoPattern.matcher(campos);
        
        while (m.find()) {
            String campo = m.group(1);
            String valorString = m.group(2);
            String variable = m.group(3);
            String literal = m.group(4);
            
            // Acceder al patrón actual via reflexión o estado compartido
            // (simplificado aquí)
        }
    }
    
    private WhereBuilder parsearWhere(WhereBuilder builder, String block) {
        // Parsear consultas a conceptos
        Pattern consultaPattern = Pattern.compile(
            "(\\w+):\\s*\\{([^}]+)}"
        );
        
        // Parsear OPTIONAL
        Pattern optionalPattern = Pattern.compile(
            "OPTIONAL\\s*\\{([^}]+)}"
        );
        
        // Parsear FILTER
        Pattern filterPattern = Pattern.compile(
            "FILTER\\s*\\(([^)]+)\\)"
        );
        
        // Parsear BIND
        Pattern bindPattern = Pattern.compile(
            "BIND\\s*\\(\\s*(\\w+)\\s*\\(([^)]*)\\)\\s+as\\s+\\?(\\w+)\\s*\\)"
        );
        
        // Implementar parsing...
        
        return builder;
    }
    
    private ThenBuilder parsearThen(ThenBuilder builder, String block) {
        // Parsear invocaciones
        Pattern invocacionPattern = Pattern.compile(
            "(\\w+)/(\\w+):\\s*\\[([^\\]]*)]"
        );
        
        Matcher m = invocacionPattern.matcher(block);
        while (m.find()) {
            String concepto = m.group(1);
            String accion = m.group(2);
            String args = m.group(3);
            
            builder.invocar(concepto, accion);
            // Parsear argumentos...
        }
        
        return builder;
    }
    
    private String extraerNombre(String sparql) {
        Pattern p = Pattern.compile("sync\\s+(\\w+)");
        Matcher m = p.matcher(sparql);
        return m.find() ? m.group(1) : "SinNombre";
    }
    
    private String extraerBloque(String sparql, String keyword) {
        Pattern p = Pattern.compile(keyword + "\\s*\\{([^}]+)}", Pattern.DOTALL);
        Matcher m = p.matcher(sparql);
        return m.find() ? m.group(1).trim() : null;
    }
}
```

### 3.2 Generador Java → SPARQL

```java
// nucleo/traductor/SparqlGenerator.java
package com.example.conceptos.nucleo.traductor;

import com.example.conceptos.nucleo.dsl.*;
import com.example.conceptos.nucleo.dsl.tipos.*;

/**
 * Genera especificación SPARQL/Turtle desde objetos Java.
 * Útil para documentación y debugging.
 * 
 * 🏗️ ARQUITECTO: Implementa este generador.
 * 🤖 IA: Lo usa para mostrar specs legibles al desarrollador.
 */
public class SparqlGenerator {
    
    public String generar(Sincronizacion sync) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("sync ").append(sync.nombre()).append("\n");
        
        // Generar WHEN
        sb.append("when {\n");
        for (PatronAccion patron : sync.when().patrones()) {
            sb.append(generarPatron(patron));
        }
        sb.append("}\n");
        
        // Generar WHERE si existe
        ClausulaWhere where = sync.where();
        if (!where.consultas().isEmpty() || !where.binds().isEmpty()) {
            sb.append("where {\n");
            sb.append(generarWhere(where));
            sb.append("}\n");
        }
        
        // Generar THEN
        sb.append("then {\n");
        for (Invocacion inv : sync.then().invocaciones()) {
            sb.append(generarInvocacion(inv));
        }
        sb.append("}\n");
        
        return sb.toString();
    }
    
    private String generarPatron(PatronAccion patron) {
        StringBuilder sb = new StringBuilder();
        sb.append("  ").append(patron.concepto())
          .append("/").append(patron.accion())
          .append(": [\n");
        
        // Entrada
        for (var entry : patron.entradaFija().entrySet()) {
            sb.append("    ").append(entry.getKey()).append(": ")
              .append(formatearValor(entry.getValue())).append(" ;\n");
        }
        for (var entry : patron.bindingsEntrada().entrySet()) {
            sb.append("    ").append(entry.getKey()).append(": ?")
              .append(entry.getValue()).append(" ;\n");
        }
        
        sb.append("  ]\n  => [\n");
        
        // Salida
        for (var entry : patron.salidaFija().entrySet()) {
            sb.append("    ").append(entry.getKey()).append(": ")
              .append(formatearValor(entry.getValue())).append(" ;\n");
        }
        for (var entry : patron.bindingsSalida().entrySet()) {
            sb.append("    ").append(entry.getKey()).append(": ?")
              .append(entry.getValue()).append(" ;\n");
        }
        
        sb.append("  ]\n");
        return sb.toString();
    }
    
    private String generarWhere(ClausulaWhere where) {
        StringBuilder sb = new StringBuilder();
        
        // Consultas
        for (ConsultaConcepto consulta : where.consultas()) {
            sb.append("  ").append(consulta.concepto()).append(": {\n");
            sb.append("    ?").append(consulta.sujeto());
            
            for (var entry : consulta.propiedadesVariable().entrySet()) {
                sb.append("\n      ").append(entry.getKey()).append(": ?")
                  .append(entry.getValue()).append(" ;");
            }
            for (var entry : consulta.propiedadesFijas().entrySet()) {
                sb.append("\n      ").append(entry.getKey()).append(": ")
                  .append(formatearValor(entry.getValue())).append(" ;");
            }
            
            sb.append("\n  }\n");
        }
        
        // Opcionales
        for (ConsultaConcepto opcional : where.opcionales()) {
            sb.append("  OPTIONAL {\n");
            sb.append("    ").append(opcional.concepto()).append(": { ... }\n");
            sb.append("  }\n");
        }
        
        // Filtros
        for (Filtro filtro : where.filtros()) {
            sb.append(generarFiltro(filtro));
        }
        
        // Binds
        for (BindExpresion bind : where.binds()) {
            sb.append("  BIND(").append(bind.funcion().name()).append("(");
            for (int i = 0; i < bind.argumentos().size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(generarArgumento(bind.argumentos().get(i)));
            }
            sb.append(") AS ?").append(bind.comoVariable()).append(")\n");
        }
        
        // Agrupar
        if (where.agruparPor() != null) {
            sb.append("  BIND(?").append(where.agruparPor()).append(" AS ?_eachthen)\n");
        }
        
        return sb.toString();
    }
    
    private String generarFiltro(Filtro filtro) {
        return switch (filtro) {
            case Filtro.Simple s -> "  FILTER(?" + s.variable() + " " + 
                operadorToSparql(s.operador()) + " " + 
                formatearValor(s.valor()) + ")\n";
            case Filtro.Compuesto c -> generarFiltro(c.izquierda()) + 
                " " + c.conector().name() + " " + generarFiltro(c.derecha());
            case Filtro.NotExists ne -> "  FILTER NOT EXISTS {\n" + 
                generarWhere(ne.subConsulta()) + "  }\n";
            case Filtro.Union u -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < u.alternativas().size(); i++) {
                    if (i > 0) sb.append(" UNION ");
                    sb.append("{\n").append(generarWhere(u.alternativas().get(i))).append("}");
                }
                yield sb.toString();
            }
        };
    }
    
    private String generarArgumento(Argumento arg) {
        return switch (arg) {
            case Argumento.Variable v -> "?" + v.nombre();
            case Argumento.Literal l -> formatearValor(l.valor());
        };
    }
    
    private String generarInvocacion(Invocacion inv) {
        StringBuilder sb = new StringBuilder();
        sb.append("  ").append(inv.concepto())
          .append("/").append(inv.accion())
          .append(": [\n");
        
        for (var entry : inv.argumentos().entrySet()) {
            sb.append("    ").append(entry.getKey()).append(": ")
              .append(generarValorArgumento(entry.getValue())).append(" ;\n");
        }
        
        sb.append("  ]\n");
        return sb.toString();
    }
    
    private String generarValorArgumento(ValorArgumento valor) {
        return switch (valor) {
            case ValorArgumento.DeBinding b -> "?" + b.binding().variable();
            case ValorArgumento.Literal l -> formatearValor(l.valor());
            case ValorArgumento.Objeto o -> generarObjeto(o.campos());
            case ValorArgumento.Lista l -> "?" + l.binding().variable();
        };
    }
    
    private String generarObjeto(Map<String, ValorArgumento> campos) {
        StringBuilder sb = new StringBuilder("[\n");
        for (var entry : campos.entrySet()) {
            sb.append("      ").append(entry.getKey()).append(": ")
              .append(generarValorArgumento(entry.getValue())).append(" ;\n");
        }
        sb.append("    ]");
        return sb.toString();
    }
    
    private String formatearValor(Object valor) {
        if (valor instanceof String s) return "\"" + s + "\"";
        if (valor instanceof Boolean || valor instanceof Number) return valor.toString();
        return "\"" + valor + "\"";
    }
    
    private String operadorToSparql(Operador op) {
        return switch (op) {
            case IGUAL -> "=";
            case NO_IGUAL -> "!=";
            case MAYOR -> ">";
            case MENOR -> "<";
            case MAYOR_IGUAL -> ">=";
            case MENOR_IGUAL -> "<=";
            case FUNCION -> "";
        };
    }
}
```

---

## PARTE 4: REQUERIMIENTOS FUNCIONALES COMPLETOS

### 4.1 Flujos de Usuario

#### Registro de Usuario
```sparql
# 1. Validar password ANTES de crear usuario
sync ValidarPasswordRegistro
when { Web/request: [method: "registro"; password: ?p] => [request: ?r] }
then { Password/validar: [password: ?p] }

# 2. Si password inválido → responder error
sync ResponderPasswordInvalido
when { 
  Web/request: [method: "registro"] => [request: ?r]
  Password/validar: [] => [error: ?e; mensaje: ?m]
}
then { Web/responder: [request: ?r; codigo: 422; error: ?e] }

# 3. Si password válido → crear usuario
sync CrearUsuarioSiPasswordValido
when {
  Web/request: [method: "registro"; nombre: ?n; email: ?e; password: ?p] => []
  Password/validar: [password: ?p] => [valid: true]
}
where { BIND(UUID() as ?userId) }
then { Usuario/registrar: [user: ?userId; nombre: ?n; email: ?e] }

# 4. Si usuario creado → establecer password
sync EstablecerPasswordDeUsuario
when {
  Usuario/registrar: [] => [user: ?u]
  Web/request: [password: ?p] => []
}
then { Password/establecer: [user: ?u; password: ?p] }

# 5. Si usuario creado → crear perfil
sync CrearPerfilPorDefecto
when { Usuario/registrar: [] => [user: ?u] }
then { Perfil/crear: [user: ?u] }

# 6. Si usuario creado → crear sesión
sync CrearSesionAlRegistrar
when {
  Usuario/registrar: [] => [user: ?u]
  Web/request: [ip: ?ip; userAgent: ?ua] => []
}
then { Sesion/crear: [user: ?u; ip: ?ip; userAgent: ?ua] }

# 7. Si usuario creado → enviar email bienvenida
sync EnviarEmailBienvenida
when { Usuario/registrar: [] => [user: ?u; nombre: ?n; email: ?e] }
then { 
  Email/encolar: [
    destinatario: ?e; 
    plantilla: "bienvenida"; 
    datos: [nombre: ?n]
  ] 
}

# 8. Si todo ok → responder éxito
sync ResponderRegistroExitoso
when {
  Usuario/registrar: [] => [user: ?u; nombre: ?n; email: ?e]
  Sesion/crear: [] => [token: ?t]
  Perfil/crear: [] => [perfil: ?p]
}
then {
  Web/responder: [
    request: ?request;
    codigo: 201;
    body: [
      user: [id: ?u; username: ?n; email: ?e];
      token: ?t
    ]
  ]
}

# 9. Auditar registro
sync AuditarRegistro
when {
  Usuario/registrar: [] => [user: ?u]
  Web/request: [ip: ?ip] => []
}
then { Auditoria/registrar: [usuario: ?u; concepto: "Usuario"; accion: "registrar"; ip: ?ip] }
```

#### Cambio de Password (con notificación email)
```sparql
# 1. Verificar password actual
sync VerificarPasswordActual
when {
  Web/request: [method: "cambiar_password"; actual: ?a] => []
  JWT/validar: [] => [user: ?u]
}
then { Password/verificar: [user: ?u; password: ?a] }

# 2. Si password actual incorrecto → error
sync ResponderPasswordActualIncorrecto
when {
  Web/request: [method: "cambiar_password"] => [request: ?r]
  Password/verificar: [] => [error: ?e]
}
then { Web/responder: [request: ?r; codigo: 401; error: "Password actual incorrecto"] }

# 3. Si password actual correcto → validar nuevo
sync ValidarNuevoPassword
when {
  Web/request: [method: "cambiar_password"; nuevo: ?n] => []
  Password/verificar: [] => [verified: true]
}
then { Password/validar: [password: ?n] }

# 4. Si nuevo password inválido → error
sync ResponderNuevoPasswordInvalido
when {
  Web/request: [method: "cambiar_password"] => [request: ?r]
  Password/validar: [] => [error: ?e; mensaje: ?m]
}
then { Web/responder: [request: ?r; codigo: 422; error: ?e; mensaje: ?m] }

# 5. Si nuevo password válido → cambiar
sync CambiarPasswordSiValido
when {
  Password/validar: [] => [valid: true]
  Password/verificar: [] => [user: ?u]
  Web/request: [nuevo: ?n] => []
}
then { Password/cambiar: [user: ?u; nuevo: ?n] }

# 6. Si password cambiado → invalidar otras sesiones
sync InvalidarOtrasSesiones
when {
  Password/cambiar: [] => [user: ?u]
  Sesion/validar: [] => [sesion: ?actual]
}
then { Sesion/invalidarTodas: [user: ?u; excepto: ?actual] }

# 7. Si password cambiado → NOTIFICAR POR EMAIL
sync NotificarCambioPassword
when { Password/cambiar: [] => [user: ?u] }
where { Usuario: { ?u email: ?email; nombre: ?nombre } }
then {
  Email/encolar: [
    destinatario: ?email;
    plantilla: "password_cambiado";
    datos: [
      nombre: ?nombre;
      fecha: NOW();
      mensaje: "Tu contraseña ha sido actualizada. Si no fuiste tú, contacta soporte."
    ]
  ]
}

# 8. Si todo ok → responder éxito
sync ResponderCambioExitoso
when {
  Password/cambiar: [] => [user: ?u]
  Sesion/invalidarTodas: [] => [count: ?c]
}
then {
  Web/responder: [
    request: ?request;
    codigo: 200;
    body: [mensaje: "Password actualizado"; sesionesInvalidadas: ?c]
  ]
}

# 9. Auditar cambio
sync AuditarCambioPassword
when {
  Password/cambiar: [] => [user: ?u]
  Web/request: [ip: ?ip] => []
}
then { Auditoria/registrar: [usuario: ?u; concepto: "Password"; accion: "cambiar"; ip: ?ip] }
```

#### Login con alerta de dispositivo nuevo
```sparql
# 1. Verificar credenciales
sync VerificarCredencialesLogin
when { Web/request: [method: "login"; email: ?e; password: ?p] => [] }
where { Usuario: { ?u email: ?e; activo: true } }
then { Password/verificar: [user: ?u; password: ?p] }

# 2. Si credenciales válidas → crear sesión
sync CrearSesionLogin
when {
  Password/verificar: [] => [user: ?u; verified: true]
  Web/request: [ip: ?ip; userAgent: ?ua] => []
}
then { Sesion/crear: [user: ?u; ip: ?ip; userAgent: ?ua] }

# 3. Verificar si es dispositivo nuevo
sync VerificarDispositivoNuevo
when {
  Password/verificar: [] => [user: ?u]
  Web/request: [ip: ?ip; userAgent: ?ua] => []
}
then { Sesion/esDispositivoNuevo: [user: ?u; ip: ?ip; userAgent: ?ua] }

# 4. Si dispositivo nuevo → ALERTAR POR EMAIL
sync AlertarDispositivoNuevo
when { 
  Sesion/esDispositivoNuevo: [] => [nuevo: true]
  Password/verificar: [] => [user: ?u]
  Web/request: [ip: ?ip; userAgent: ?ua] => []
}
where { Usuario: { ?u email: ?email; nombre: ?nombre } }
then {
  Email/encolar: [
    destinatario: ?email;
    plantilla: "alerta_dispositivo";
    datos: [
      nombre: ?nombre;
      ip: ?ip;
      dispositivo: ?ua;
      fecha: NOW();
      mensaje: "Se detectó un inicio de sesión desde un nuevo dispositivo."
    ]
  ]
}

# 5. Responder login exitoso
sync ResponderLoginExitoso
when {
  Sesion/crear: [] => [token: ?t]
  Password/verificar: [] => [user: ?u]
}
where {
  Usuario: { ?u nombre: ?n; email: ?e }
  Perfil: { ?u perfil: ?p. ?p bio: ?bio; imagen: ?img }
}
then {
  Web/responder: [
    codigo: 200;
    body: [
      user: [id: ?u; username: ?n; email: ?e; bio: ?bio; image: ?img];
      token: ?t
    ]
  ]
}
```

#### Recuperación de Password
```sparql
# 1. Solicitar recuperación
sync GenerarTokenRecuperacion
when { Web/request: [method: "recuperar_password"; email: ?e] => [] }
where { Usuario: { ?u email: ?e; activo: true } }
then { TokenRecuperacion/generar: [user: ?u; minutosExpiracion: 30] }

# 2. Enviar email con link
sync EnviarEmailRecuperacion
when { TokenRecuperacion/generar: [] => [user: ?u; codigo: ?c] }
where { Usuario: { ?u email: ?email; nombre: ?nombre } }
then {
  Email/encolar: [
    destinatario: ?email;
    plantilla: "recuperar_password";
    datos: [
      nombre: ?nombre;
      codigo: ?c;
      url: CONCAT("https://app.com/reset?code=", ?c);
      expiracion: "30 minutos"
    ]
  ]
}

# 3. Responder (siempre igual por seguridad)
sync ResponderRecuperacionSolicitada
when { Web/request: [method: "recuperar_password"] => [request: ?r] }
then {
  Web/responder: [
    request: ?r;
    codigo: 200;
    body: [mensaje: "Si el email existe, recibirás instrucciones"]
  ]
}

# 4. Validar token al resetear
sync ValidarTokenRecuperacion
when { Web/request: [method: "resetear_password"; codigo: ?c; nuevo: ?n] => [] }
then { TokenRecuperacion/validar: [codigo: ?c] }

# 5. Si token válido → validar nuevo password
sync ValidarNuevoPasswordRecuperacion
when {
  TokenRecuperacion/validar: [] => [user: ?u]
  Web/request: [nuevo: ?n] => []
}
then { Password/validar: [password: ?n] }

# 6. Si password válido → establecer
sync EstablecerPasswordRecuperado
when {
  Password/validar: [] => [valid: true]
  TokenRecuperacion/validar: [] => [user: ?u; token: ?t]
  Web/request: [nuevo: ?n] => []
}
then { Password/establecer: [user: ?u; password: ?n] }

# 7. Marcar token como usado
sync MarcarTokenUsado
when {
  Password/establecer: [] => [user: ?u]
  TokenRecuperacion/validar: [] => [token: ?t]
}
then { TokenRecuperacion/marcarUsado: [token: ?t] }

# 8. Invalidar todas las sesiones
sync InvalidarSesionesRecuperacion
when {
  Password/establecer: [] => [user: ?u]
  TokenRecuperacion/validar: [] => []
}
then { Sesion/invalidarTodas: [user: ?u] }

# 9. Notificar password restablecido
sync NotificarPasswordRestablecido
when {
  Password/establecer: [] => [user: ?u]
  TokenRecuperacion/marcarUsado: [] => []
}
where { Usuario: { ?u email: ?email; nombre: ?nombre } }
then {
  Email/encolar: [
    destinatario: ?email;
    plantilla: "password_restablecido";
    datos: [
      nombre: ?nombre;
      mensaje: "Tu contraseña ha sido restablecida exitosamente."
    ]
  ]
}

# 10. Responder éxito
sync ResponderPasswordRestablecido
when {
  Password/establecer: [] => []
  TokenRecuperacion/marcarUsado: [] => []
}
then {
  Web/responder: [
    codigo: 200;
    body: [mensaje: "Password restablecido exitosamente"]
  ]
}
```

### 4.2 Procesamiento de Emails (Asíncrono)

```sparql
# Procesar cola de emails
sync ProcesarColaEmail
when { Email/encolar: [] => [email: ?e] }
then { Email/enviar: [email: ?e] }

# Marcar email enviado
sync MarcarEmailEnviado
when { Email/enviar: [] => [email: ?e] }
then { Email/marcarEnviado: [email: ?e] }

# Reintentar email fallido (si intentos < 3)
sync ReintentarEmailFallido
when { Email/enviar: [] => [error: ?err; email: ?e] }
where {
  Email: { ?e intentos: ?i }
  FILTER(?i < 3)
}
then { Email/reintentar: [email: ?e] }

# Marcar como fallido definitivo (si intentos >= 3)
sync MarcarEmailFallidoDefinitivo
when { Email/enviar: [] => [error: ?err; email: ?e] }
where {
  Email: { ?e intentos: ?i }
  FILTER(?i >= 3)
}
then { Email/marcarFallido: [email: ?e; error: ?err] }
```

---

## PARTE 5: CONCEPTOS COMPLETOS

### 5.1 Concepto Email

```java
@Concepto(nombre = "Email", proposito = "enviar notificaciones por correo electrónico")
@ConceptoCatalogo(
    id = "com.example/Email/1.0",
    dominios = {"notificaciones", "comunicacion"},
    dependencias = {}
)
public class EmailConcepto {
    
    public static ConceptoSpec especificacion() {
        return ConceptoSpec.builder()
            .nombre("Email")
            .proposito("enviar notificaciones por correo electrónico")
            .parametrosTipo("E")
            .estado(e -> e
                .conjunto("emails", "E")
                .relacion("destinatario", "E", "String")
                .relacion("asunto", "E", "String")
                .relacion("cuerpo", "E", "String")
                .relacion("plantilla", "E", "String")
                .relacion("estado", "E", "EstadoEmail")
                .relacion("intentos", "E", "Integer")
                .relacion("fechaEnvio", "E", "Timestamp"))
            .accion(a -> a
                .nombre("encolar")
                .entrada(p -> p
                    .campo("destinatario", String.class)
                    .campo("plantilla", String.class)
                    .campo("datos", Map.class))
                .salidaExito(s -> s.campo("email", "E")))
            .accion(a -> a
                .nombre("enviar")
                .entrada(p -> p.campo("email", "E"))
                .salidaExito(s -> s.campo("email", "E"))
                .salidaError(s -> s.campo("error", String.class)))
            .accion(a -> a
                .nombre("marcarEnviado")
                .entrada(p -> p.campo("email", "E"))
                .salidaExito(s -> s.campo("email", "E")))
            .accion(a -> a
                .nombre("marcarFallido")
                .entrada(p -> p
                    .campo("email", "E")
                    .campo("error", String.class))
                .salidaExito(s -> s.campo("email", "E")))
            .accion(a -> a
                .nombre("reintentar")
                .entrada(p -> p.campo("email", "E"))
                .salidaExito(s -> s.campo("email", "E")))
            .build();
    }
}
```

```java
@Component
public class EmailAcciones {
    
    private final PlantillasEmail plantillas;
    
    @Accion(nombre = "encolar")
    public ResultadoAccion<Map<String, Object>> encolar(Map<String, Object> entrada) {
        String destinatario = (String) entrada.get("destinatario");
        String plantilla = (String) entrada.get("plantilla");
        Map<String, Object> datos = (Map<String, Object>) entrada.get("datos");
        
        // Validar email
        if (!esEmailValido(destinatario)) {
            return ResultadoAccion.error("EMAIL_INVALIDO", "Formato de email inválido");
        }
        
        // Renderizar plantilla
        String asunto = plantillas.obtenerAsunto(plantilla, datos);
        String cuerpo = plantillas.renderizar(plantilla, datos);
        
        UUID emailId = UUID.randomUUID();
        
        return ResultadoAccion.exito(Map.of(
            "email", emailId,
            "destinatario", destinatario,
            "asunto", asunto,
            "cuerpo", cuerpo,
            "plantilla", plantilla,
            "estado", "PENDIENTE",
            "intentos", 0
        ));
    }
    
    @Accion(nombre = "enviar")
    public ResultadoAccion<Map<String, Object>> enviar(Map<String, Object> entrada) {
        UUID emailId = (UUID) entrada.get("email");
        String destinatario = (String) entrada.get("destinatario");
        String asunto = (String) entrada.get("asunto");
        String cuerpo = (String) entrada.get("cuerpo");
        int intentos = (int) entrada.getOrDefault("intentos", 0);
        
        // Aquí iría la lógica de envío real
        // Por ahora simulamos éxito
        
        return ResultadoAccion.exito(Map.of(
            "email", emailId,
            "intentos", intentos + 1,
            "fechaEnvio", Instant.now()
        ));
    }
    
    @Accion(nombre = "marcarEnviado")
    public ResultadoAccion<Map<String, Object>> marcarEnviado(Map<String, Object> entrada) {
        UUID emailId = (UUID) entrada.get("email");
        return ResultadoAccion.exito(Map.of(
            "email", emailId,
            "estado", "ENVIADO"
        ));
    }
    
    @Accion(nombre = "marcarFallido")
    public ResultadoAccion<Map<String, Object>> marcarFallido(Map<String, Object> entrada) {
        UUID emailId = (UUID) entrada.get("email");
        String error = (String) entrada.get("error");
        return ResultadoAccion.exito(Map.of(
            "email", emailId,
            "estado", "FALLIDO",
            "error", error
        ));
    }
    
    @Accion(nombre = "reintentar")
    public ResultadoAccion<Map<String, Object>> reintentar(Map<String, Object> entrada) {
        // Simplemente re-encola para envío
        return ResultadoAccion.exito(entrada);
    }
    
    private boolean esEmailValido(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}
```

### 5.2 Plantillas de Email

```java
@Component
public class PlantillasEmail {
    
    private static final Map<String, PlantillaConfig> PLANTILLAS = Map.of(
        "bienvenida", new PlantillaConfig(
            "¡Bienvenido a nuestra plataforma, ${nombre}!",
            """
            Hola ${nombre},
            
            ¡Gracias por registrarte! Tu cuenta ha sido creada exitosamente.
            
            Saludos,
            El equipo
            """
        ),
        "password_cambiado", new PlantillaConfig(
            "Tu contraseña ha sido actualizada",
            """
            Hola ${nombre},
            
            ${mensaje}
            
            Fecha: ${fecha}
            
            Si no reconoces esta actividad, contacta a soporte inmediatamente.
            
            Saludos,
            El equipo
            """
        ),
        "alerta_dispositivo", new PlantillaConfig(
            "Nuevo inicio de sesión detectado",
            """
            Hola ${nombre},
            
            ${mensaje}
            
            Detalles:
            - IP: ${ip}
            - Dispositivo: ${dispositivo}
            - Fecha: ${fecha}
            
            Si no fuiste tú, cambia tu contraseña inmediatamente.
            
            Saludos,
            El equipo
            """
        ),
        "recuperar_password", new PlantillaConfig(
            "Recupera tu contraseña",
            """
            Hola ${nombre},
            
            Recibimos una solicitud para restablecer tu contraseña.
            
            Haz clic aquí para continuar: ${url}
            
            Este enlace expirará en ${expiracion}.
            
            Si no solicitaste esto, ignora este mensaje.
            
            Saludos,
            El equipo
            """
        ),
        "password_restablecido", new PlantillaConfig(
            "Contraseña restablecida",
            """
            Hola ${nombre},
            
            ${mensaje}
            
            Ya puedes iniciar sesión con tu nueva contraseña.
            
            Saludos,
            El equipo
            """
        ),
        "cuenta_eliminada", new PlantillaConfig(
            "Tu cuenta ha sido eliminada",
            """
            Hola ${nombre},
            
            Tu cuenta ha sido eliminada según tu solicitud.
            
            Tus datos serán purgados permanentemente en 30 días.
            
            Si deseas recuperar tu cuenta, contacta a soporte antes de ese plazo.
            
            Saludos,
            El equipo
            """
        )
    );
    
    public String obtenerAsunto(String plantilla, Map<String, Object> datos) {
        var config = PLANTILLAS.get(plantilla);
        if (config == null) return "Notificación";
        return reemplazarVariables(config.asunto(), datos);
    }
    
    public String renderizar(String plantilla, Map<String, Object> datos) {
        var config = PLANTILLAS.get(plantilla);
        if (config == null) return "";
        return reemplazarVariables(config.cuerpo(), datos);
    }
    
    private String reemplazarVariables(String template, Map<String, Object> datos) {
        String resultado = template;
        for (var entry : datos.entrySet()) {
            resultado = resultado.replace(
                "${" + entry.getKey() + "}", 
                String.valueOf(entry.getValue())
            );
        }
        return resultado;
    }
    
    record PlantillaConfig(String asunto, String cuerpo) {}
}
```

---

## PARTE 6: PRUEBAS EXHAUSTIVAS

### 6.1 Pruebas de Mapeo DSL

```java
class DslMapeoTest {
    
    private SparqlParser parser = new SparqlParser();
    private SparqlGenerator generator = new SparqlGenerator();
    
    @Test
    @DisplayName("SPARQL → Java → SPARQL produce resultado equivalente")
    void roundTrip() {
        String sparqlOriginal = """
            sync NotificarCambioPassword
            when {
              Password/cambiar: [user: ?user] => [user: ?user]
            }
            where {
              Usuario: { ?user email: ?email; nombre: ?nombre }
            }
            then {
              Email/encolar: [
                destinatario: ?email;
                plantilla: "password_cambiado";
                datos: [nombre: ?nombre]
              ]
            }
            """;
        
        // Parse SPARQL → Java
        Sincronizacion sync = parser.parsear(sparqlOriginal);
        
        // Generate Java → SPARQL
        String sparqlGenerado = generator.generar(sync);
        
        // Re-parse para comparar estructura
        Sincronizacion syncReparsed = parser.parsear(sparqlGenerado);
        
        assertThat(syncReparsed.nombre()).isEqualTo(sync.nombre());
        assertThat(syncReparsed.when().patrones()).hasSameSizeAs(sync.when().patrones());
    }
    
    @Test
    @DisplayName("Java Fluido produce SPARQL válido")
    void javaAProduceSparqlValido() {
        Sincronizacion sync = Sincronizacion.builder()
            .nombre("TestSync")
            .when(w -> w
                .patron("Password", "cambiar")
                    .bindEntrada("user", "user")
                    .requiereExito()
                    .bindSalida("user", "user"))
            .where(w -> w
                .consultarConcepto("Usuario")
                    .sujeto("user")
                    .propiedad("email", "email")
                    .propiedad("nombre", "nombre"))
            .then(t -> t
                .invocar("Email", "encolar")
                    .argumento("destinatario", Binding.de("email"))
                    .argumentoFijo("plantilla", "password_cambiado"))
            .build();
        
        String sparql = generator.generar(sync);
        
        assertThat(sparql).contains("sync TestSync");
        assertThat(sparql).contains("Password/cambiar");
        assertThat(sparql).contains("?user");
        assertThat(sparql).contains("Usuario:");
        assertThat(sparql).contains("Email/encolar");
    }
}
```

### 6.2 Pruebas de Flujo con Notificaciones Email

```java
@SpringBootTest
class CambioPasswordConNotificacionTest {
    
    @Autowired
    private MotorSincronizacion motor;
    
    @MockBean
    private EmailAdaptador emailAdaptador;
    
    @Test
    @DisplayName("Cambio de password exitoso envía email de notificación")
    void cambioExitosoEnviaNotificacion() {
        // Given: usuario existente
        UUID userId = UUID.randomUUID();
        prepararUsuario(userId, "test@example.com", "TestUser");
        
        // When: cambio de password exitoso
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "cambiar_password",
            "actual", "OldPass123",
            "nuevo", "NewPass456",
            "token", generarToken(userId)
        ));
        
        // Then: se encola email de notificación
        var registros = motor.obtenerRegistrosPorConcepto("Email");
        var emailEncolado = registros.stream()
            .filter(r -> r.accion().equals("encolar"))
            .findFirst()
            .orElseThrow();
        
        assertThat(emailEncolado.entrada())
            .containsEntry("destinatario", "test@example.com")
            .containsEntry("plantilla", "password_cambiado");
        
        var datos = (Map<String, Object>) emailEncolado.entrada().get("datos");
        assertThat(datos).containsEntry("nombre", "TestUser");
    }
    
    @Test
    @DisplayName("Password actual incorrecto NO envía email")
    void passwordIncorrectoNoEnviaEmail() {
        // Given
        UUID userId = UUID.randomUUID();
        prepararUsuario(userId, "test@example.com", "TestUser");
        
        // When: password incorrecto
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "cambiar_password",
            "actual", "WrongPassword",
            "nuevo", "NewPass456",
            "token", generarToken(userId)
        ));
        
        // Then: NO se encola email
        var registros = motor.obtenerRegistrosPorConcepto("Email");
        var emailsEncolados = registros.stream()
            .filter(r -> r.accion().equals("encolar"))
            .count();
        
        assertThat(emailsEncolados).isZero();
    }
}
```

### 6.3 Pruebas de Login con Alerta de Dispositivo

```java
class LoginConAlertaDispositivoTest {
    
    @Test
    @DisplayName("Login desde dispositivo nuevo envía alerta por email")
    void loginDispositivoNuevoEnviaAlerta() {
        // Given: usuario existente sin sesiones previas
        UUID userId = UUID.randomUUID();
        prepararUsuario(userId, "user@example.com", "Usuario");
        
        // When: login desde nuevo dispositivo
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "login",
            "email", "user@example.com",
            "password", "ValidPass123",
            "ip", "192.168.1.100",
            "userAgent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
        ));
        
        // Then: se detecta dispositivo nuevo
        var esNuevo = motor.obtenerRegistros("Sesion", "esDispositivoNuevo");
        assertThat(esNuevo).isNotEmpty();
        assertThat(esNuevo.get(0).salida()).containsEntry("nuevo", true);
        
        // Y se envía alerta
        var alertas = motor.obtenerRegistros("Email", "encolar")
            .stream()
            .filter(r -> r.entrada().get("plantilla").equals("alerta_dispositivo"))
            .toList();
        
        assertThat(alertas).hasSize(1);
        var datos = (Map<String, Object>) alertas.get(0).entrada().get("datos");
        assertThat(datos)
            .containsEntry("ip", "192.168.1.100")
            .containsKey("dispositivo");
    }
    
    @Test
    @DisplayName("Login desde dispositivo conocido NO envía alerta")
    void loginDispositivoConocidoNoEnviaAlerta() {
        // Given: usuario con sesión previa desde misma IP
        UUID userId = UUID.randomUUID();
        prepararUsuarioConSesion(userId, "user@example.com", "192.168.1.100");
        
        // When: login desde misma IP
        motor.iniciarFlujo("Web", "request", Map.of(
            "metodo", "login",
            "email", "user@example.com",
            "password", "ValidPass123",
            "ip", "192.168.1.100",
            "userAgent", "Mozilla/5.0"
        ));
        
        // Then: NO se envía alerta
        var alertas = motor.obtenerRegistros("Email", "encolar")
            .stream()
            .filter(r -> r.entrada().get("plantilla").equals("alerta_dispositivo"))
            .count();
        
        assertThat(alertas).isZero();
    }
}
```

---

## PARTE 7: ROLES Y DIVISIÓN DE TRABAJO

| Componente | 🏗️ Arquitecto | 🤖 IA | 👨‍💻 Desarrollador |
|------------|---------------|-------|-------------------|
| **DSL Types** (records, sealed) | ✅ Diseña y define | — | — |
| **Builders** (When, Where, Then) | ✅ Implementa | — | — |
| **Parser SPARQL→Java** | ✅ Implementa | — | — |
| **Generator Java→SPARQL** | ✅ Implementa | — | — |
| **Motor Sincronización** | ✅ Implementa | — | — |
| **Especificación Concepto** | Revisa | ✅ Genera desde prompt | Ajusta |
| **Acciones (funciones puras)** | Define patrón | ✅ Genera desde spec | Revisa |
| **Adaptadores IO** | Define interfaces | Puede generar básico | ✅ Implementa |
| **Sincronizaciones SPARQL** | Define patrones | ✅ Genera desde reqs | Revisa |
| **Sincronizaciones Java** | — | ✅ Traduce de SPARQL | Revisa |
| **Plantillas Email** | — | Puede generar | ✅ Diseña contenido |
| **Pruebas Mapeo** | Define casos | ✅ Genera | Amplía |
| **Pruebas Flujo** | Define escenarios | ✅ Genera | ✅ Valida |

---

## PARTE 8: ENTREGABLES

1. **Estructura de proyecto** completa
2. **Núcleo DSL** (tipos, builders, parser, generator)
3. **Motor de Sincronización** con soporte DSL
4. **Todos los Conceptos** (Usuario, Password, Perfil, Sesion, TokenRecuperacion, Email, JWT, Auditoria, Web)
5. **Todas las Sincronizaciones** en formato SPARQL y Java equivalente
6. **Plantillas de Email** 
7. **Adaptadores** (JPA, Email SMTP)
8. **Pruebas de Mapeo** DSL bidireccional
9. **Pruebas de Flujo** con notificaciones
10. **Documentación** del mapeo exhaustivo
11. **Catálogo** de conceptos
12. **Diagramas** de flujo (Mermaid)

---

## RESTRICCIONES

- Java 21 con records, sealed interfaces, pattern matching
- Spring Boot 3.x
- Sin Lombok
- Código en español
- **Todo SPARQL debe tener equivalente Java Fluido documentado**
- **Todo Java Fluido debe poder generar SPARQL válido**
- Las acciones son funciones puras
- Los conceptos son independientes
- Las sincronizaciones NO acceden directamente a repositorios