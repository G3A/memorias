package com.example.conceptos.nucleo.sincronizacion;

import com.example.conceptos.nucleo.concepto.ResultadoAccion;
import com.example.conceptos.nucleo.dsl.Sincronizacion;
import com.example.conceptos.nucleo.dsl.tipos.*;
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
    private final List<com.example.conceptos.nucleo.dsl.Sincronizacion> sincronizaciones = new ArrayList<>();

    // Ejecutores de acciones por concepto
    private final Map<String, Map<String, Function<Map<String, Object>, ResultadoAccion<?>>>> ejecutores = new ConcurrentHashMap<>();

    // Aristas de sincronización ya ejecutadas (para idempotencia)
    private final Set<String> aristasSincronizacion = ConcurrentHashMap.newKeySet();

    // Estado de patrones coincididos por sincronización
    private final Map<UUID, Set<Integer>> patronesCoincididos = new ConcurrentHashMap<>();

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

            // Obtener patrones coincididos para esta sync
            var syncPatrones = patronesCoincididos.computeIfAbsent(sync.id(), k -> new HashSet<>());

            // Verificar cuáles patrones coinciden con esta acción
            var clausulaWhen = sync.when();
            boolean algunPatronCoincidio = false;
            Map<String, Object> bindingsAcumulados = new HashMap<>();

            for (int i = 0; i < clausulaWhen.patrones().size(); i++) {
                var patron = clausulaWhen.patrones().get(i);
                var bindingsOpt = coincidirPatron(patron, completacion);
                if (bindingsOpt.isPresent()) {
                    syncPatrones.add(i);
                    bindingsAcumulados.putAll(bindingsOpt.get());
                    algunPatronCoincidio = true;
                }
            }

            // Si algún patrón coincidió, verificar si todos los patrones están completos
            if (algunPatronCoincidio && syncPatrones.size() == clausulaWhen.patrones().size()) {
                // Ejecutar cláusula WHERE
                Map<String, Object> bindingsExtendidos = ejecutarWhere(sync.where(), bindingsAcumulados);

                // Marcar como procesada (antes de ejecutar para idempotencia)
                aristasSincronizacion.add(aristaId);

                log.info("Sync disparada: {} con bindings: {}", sync.nombre(), bindingsExtendidos);

                // Ejecutar cláusula THEN
                for (Invocacion invocacion : sync.then().invocaciones()) {
                    Map<String, Object> args = resolverArgumentos(invocacion.argumentos(), bindingsExtendidos);
                    ejecutarAccion(
                        completacion.flujoId(),
                        invocacion.concepto(),
                        invocacion.accion(),
                        args,
                        sync.id(),
                        Set.of(completacion.id())
                    );
                }

                // Limpiar estado de patrones para esta sync
                syncPatrones.clear();
            }
        }
    }

    private Optional<Map<String, Object>> coincidirPatron(PatronAccion patron, RegistroAccion registro) {
        Map<String, Object> bindings = new HashMap<>();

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
        if (!patron.entradaFija().isEmpty()) {
            for (var entry : patron.entradaFija().entrySet()) {
                if (!Objects.equals(registro.entrada().get(entry.getKey()), entry.getValue())) {
                    return Optional.empty();
                }
            }
        }

        // Extraer bindings de entrada
        if (!patron.bindingsEntrada().isEmpty()) {
            for (var entry : patron.bindingsEntrada().entrySet()) {
                bindings.put(entry.getValue(), registro.entrada().get(entry.getKey()));
            }
        }

        // Extraer bindings de salida
        if (!patron.bindingsSalida().isEmpty()) {
            for (var entry : patron.bindingsSalida().entrySet()) {
                bindings.put(entry.getValue(), registro.salida().get(entry.getKey()));
            }
        }

        return Optional.of(bindings);
    }

    private Optional<Map<String, Object>> coincidirWhen(ClausulaWhen clausulaWhen,
                                                          RegistroAccion registro) {
        return coincidirWhen(clausulaWhen.patrones(), registro);
    }

    private Optional<Map<String, Object>> coincidirWhen(List<PatronAccion> patrones,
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
            if (!patron.entradaFija().isEmpty()) {
                for (var entry : patron.entradaFija().entrySet()) {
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
        Map<String, Object> map = new HashMap<>();
        if (resultado.esExito()) {
            Object valor = resultado.valor().get();
            if (valor instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> m = (Map<String, Object>) valor;
                map.putAll(m);
            } else {
                map.put("valor", valor);
            }
        } else {
            // Error case
            if (resultado instanceof ResultadoAccion.Error<?> e) {
                map.put("error", e.codigo());
                map.put("mensaje", e.mensaje());
            }
        }
        return map;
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
        patronesCoincididos.clear();
    }

    private Map<String, Object> ejecutarWhere(ClausulaWhere where, Map<String, Object> bindings) {
        Map<String, Object> extended = new HashMap<>(bindings);
        for (BindExpresion bind : where.binds()) {
            Object value = ejecutarBind(bind, extended);
            extended.put(bind.comoVariable(), value);
        }
        return extended;
    }

    private Object ejecutarBind(BindExpresion bind, Map<String, Object> bindings) {
        if (bind.funcion() == Funcion.UUID) {
            return UUID.randomUUID();
        }
        // Add other functions as needed
        return null;
    }

    private Map<String, Object> resolverArgumentos(Map<String, ValorArgumento> argumentos, Map<String, Object> bindings) {
        Map<String, Object> resolved = new HashMap<>();
        for (var entry : argumentos.entrySet()) {
            Object value = resolverValor(entry.getValue(), bindings);
            if (value != null) {
                resolved.put(entry.getKey(), value);
            }
        }
        return resolved;
    }

    private Object resolverValor(ValorArgumento valor, Map<String, Object> bindings) {
        return switch (valor) {
            case ValorArgumento.DeBinding b -> bindings.get(b.binding().variable());
            case ValorArgumento.Literal l -> l.valor();
            case ValorArgumento.Objeto o -> resolverArgumentos(o.campos(), bindings);
            case ValorArgumento.Lista l -> bindings.get(l.binding().variable());
        };
    }
}