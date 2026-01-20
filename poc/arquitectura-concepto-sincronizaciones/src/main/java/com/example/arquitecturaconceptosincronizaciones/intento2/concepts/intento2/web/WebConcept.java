package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.web;


import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Concepto Bootstrap que encapsula los detalles de HTTP
 * y actúa como punto de entrada al sistema.
 */
public class WebConcept implements Concept {
    
    public record Request(UUID id, String method, Map<String, Object> params) {}
    public record Response(UUID requestId, int code, Object body, String error) {}
    
    private final Map<UUID, Response> responses = new ConcurrentHashMap<>();
    
    @Override
    public String getName() {
        return "Web";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "request" -> handleRequest(input);
            case "respond" -> handleRespond(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult handleRequest(Map<String, Object> input) {
        UUID requestId = UUID.randomUUID();
        // Simplemente registrar la solicitud y devolver el ID
        return new ActionResult.Success(Map.of(
            "request", requestId,
            "method", input.get("method")
        ));
    }
    
    private ActionResult handleRespond(Map<String, Object> input) {
        UUID requestId = (UUID) input.get("request");
        int code = input.containsKey("code") ? (int) input.get("code") : 200;
        Object body = input.get("body");
        String error = (String) input.get("error");
        
        Response response = new Response(requestId, code, body, error);
        responses.put(requestId, response);
        
        return new ActionResult.Success(Map.of("response", response));
    }
    
    public Response getResponse(UUID requestId) {
        return responses.get(requestId);
    }
}