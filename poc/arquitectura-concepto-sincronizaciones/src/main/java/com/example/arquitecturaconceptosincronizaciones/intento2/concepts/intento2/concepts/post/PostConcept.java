package com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.post;

import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.ActionResult;
import com.example.arquitecturaconceptosincronizaciones.intento2.concepts.intento2.concepts.core.Concept;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Concept Post
 * Purpose: Permitir a usuarios crear y gestionar publicaciones
 * 
 * State:
 *   posts: Set<UUID>
 *   title: UUID -> String
 *   body: UUID -> String
 *   author: UUID -> UUID (referencia polimórfica a usuario)
 *   createdAt: UUID -> Instant
 */
public class PostConcept implements Concept {
    
    private final Set<UUID> posts = ConcurrentHashMap.newKeySet();
    private final Map<UUID, String> titles = new ConcurrentHashMap<>();
    private final Map<UUID, String> bodies = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> authors = new ConcurrentHashMap<>();
    private final Map<UUID, Instant> createdAts = new ConcurrentHashMap<>();
    
    @Override
    public String getName() {
        return "Post";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "create" -> create(input);
            case "delete" -> delete(input);
            case "update" -> update(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    /**
     * create [ post: UUID ; title: String ; body: String ; author: UUID ] 
     *        => [ post: UUID ]
     */
    private ActionResult create(Map<String, Object> input) {
        UUID postId = (UUID) input.get("post");
        String title = (String) input.get("title");
        String body = (String) input.get("body");
        UUID author = (UUID) input.get("author");
        
        if (title == null || title.isBlank()) {
            return new ActionResult.Failure("Title is required");
        }
        if (body == null || body.isBlank()) {
            return new ActionResult.Failure("Body is required");
        }
        if (author == null) {
            return new ActionResult.Failure("Author is required");
        }
        
        posts.add(postId);
        titles.put(postId, title);
        bodies.put(postId, body);
        authors.put(postId, author);
        createdAts.put(postId, Instant.now());
        
        return new ActionResult.Success(Map.of("post", postId));
    }
    
    /**
     * delete [ post: UUID ; requestedBy: UUID ] => [ post: UUID ]
     * delete [ post: UUID ; requestedBy: UUID ] => [ error: String ]
     */
    private ActionResult delete(Map<String, Object> input) {
        UUID postId = (UUID) input.get("post");
        UUID requestedBy = (UUID) input.get("requestedBy");
        
        if (!posts.contains(postId)) {
            return new ActionResult.Failure("Post not found");
        }
        
        UUID author = authors.get(postId);
        if (!author.equals(requestedBy)) {
            return new ActionResult.Failure("Only the author can delete this post");
        }
        
        posts.remove(postId);
        titles.remove(postId);
        bodies.remove(postId);
        authors.remove(postId);
        createdAts.remove(postId);
        
        return new ActionResult.Success(Map.of("post", postId));
    }
    
    private ActionResult update(Map<String, Object> input) {
        UUID postId = (UUID) input.get("post");
        UUID requestedBy = (UUID) input.get("requestedBy");
        
        if (!posts.contains(postId)) {
            return new ActionResult.Failure("Post not found");
        }
        
        UUID author = authors.get(postId);
        if (!author.equals(requestedBy)) {
            return new ActionResult.Failure("Only the author can update this post");
        }
        
        if (input.containsKey("title")) {
            titles.put(postId, (String) input.get("title"));
        }
        if (input.containsKey("body")) {
            bodies.put(postId, (String) input.get("body"));
        }
        
        return new ActionResult.Success(Map.of("post", postId));
    }
    
    // Métodos de consulta de estado
    public Optional<UUID> getAuthor(UUID postId) {
        return Optional.ofNullable(authors.get(postId));
    }
    
    public List<UUID> getPostsByAuthor(UUID authorId) {
        return authors.entrySet().stream()
            .filter(e -> e.getValue().equals(authorId))
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    public boolean exists(UUID postId) {
        return posts.contains(postId);
    }
}