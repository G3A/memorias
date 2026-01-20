package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento1.motor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

// 4. El Motor de Sincronización (The Engine)
// Orquesta todo. Los conceptos no se llaman entre sí, el motor lo hace.
public class SyncEngine {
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
