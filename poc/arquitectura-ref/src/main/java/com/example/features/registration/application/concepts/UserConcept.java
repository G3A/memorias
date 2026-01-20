package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.model.*;
import com.example.features.registration.domain.ports.EmailService;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.shared.domain.ActionResult;
import com.example.shared.domain.Concept;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

public class UserConcept implements Concept {
    
    private static final Logger logger = LoggerFactory.getLogger(UserConcept.class);
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    
    public UserConcept(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }
    
    @Override
    public String getName() {
        return "User";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "register" -> register(input);
            case "delete" -> delete(input);
            case "findByEmail" -> findByEmail(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult register(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            String nameRaw = (String) input.get("name");
            String emailRaw = (String) input.get("email");
            
            UserId userId = new UserId(userIdRaw);
            Username username;
            Email email;
            
            try {
                username = Username.of(nameRaw);
            } catch (IllegalArgumentException e) {
                return new ActionResult.Failure(e.getMessage());
            }
            
            try {
                email = Email.of(emailRaw);
            } catch (IllegalArgumentException e) {
                return new ActionResult.Failure("Valid email is required");
            }
            
            if (userRepository.existsByUsername(username)) {
                return new ActionResult.Failure("Username already exists");
            }
            if (userRepository.existsByEmail(email)) {
                return new ActionResult.Failure("Email already exists");
            }
            
            User user = User.create(userId, username, email);
            userRepository.save(user);
            
            try {
                emailService.sendWelcomeEmail(email, username.value());
            } catch (Exception e) {
                logger.warn("Failed to send welcome email to {}", email, e);
            }
            
            logger.info("User registered: {} ({})", username, userId);
            
            return new ActionResult.Success(Map.of("user", userId.value()));
            
        } catch (Exception e) {
            logger.error("Error registering user", e);
            return new ActionResult.Failure("Registration failed: " + e.getMessage());
        }
    }
    
    private ActionResult delete(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            UserId userId = new UserId(userIdRaw);
            
            if (userRepository.findById(userId).isEmpty()) {
                return new ActionResult.Failure("User not found");
            }
            
            userRepository.delete(userId);
            
            logger.info("User deleted: {}", userId);
            
            return new ActionResult.Success(Map.of(
                "user", userId.value(),
                "deleted", true
            ));
            
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            return new ActionResult.Failure("Delete failed: " + e.getMessage());
        }
    }
    
    private ActionResult findByEmail(Map<String, Object> input) {
        try {
            String emailRaw = (String) input.get("email");
            Email email = Email.of(emailRaw);
            
            // OPCIÓN 1: Usar cast explícito con el tipo base
            return userRepository.findByEmail(email)
                .<ActionResult>map(user -> new ActionResult.Success(Map.of(
                    "user", user.getId().value(),
                    "name", user.getUsername().value(),
                    "email", user.getEmail().value()
                )))
                .orElse(new ActionResult.Failure("User not found"));
                
        } catch (IllegalArgumentException e) {
            return new ActionResult.Failure("Invalid email format");
        }
    }
    
    // Métodos de consulta para sincronizaciones
    public boolean exists(UUID userId) {
        return userRepository.findById(new UserId(userId)).isPresent();
    }
    
    public boolean existsByUsername(String username) {
        try {
            return userRepository.existsByUsername(Username.of(username));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}