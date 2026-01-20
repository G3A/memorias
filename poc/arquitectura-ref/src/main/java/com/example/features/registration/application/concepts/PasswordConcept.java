package com.example.features.registration.application.concepts;

import com.example.features.registration.domain.model.HashedPassword;
import com.example.features.registration.domain.model.Password;
import com.example.features.registration.domain.model.UserId;
import com.example.features.registration.domain.ports.PasswordRepository;
import com.example.features.registration.domain.services.PasswordHasher;
import com.example.shared.domain.ActionResult;
import com.example.shared.domain.Concept;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PasswordConcept implements Concept {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordConcept.class);
    
    private final PasswordRepository passwordRepository;
    private final PasswordHasher passwordHasher;
    
    public PasswordConcept(PasswordRepository passwordRepository, PasswordHasher passwordHasher) {
        this.passwordRepository = passwordRepository;
        this.passwordHasher = passwordHasher;
    }
    
    @Override
    public String getName() {
        return "Password";
    }
    
    @Override
    public ActionResult execute(String actionName, Map<String, Object> input) {
        return switch (actionName) {
            case "set" -> set(input);
            case "check" -> check(input);
            case "validate" -> validate(input);
            default -> new ActionResult.Failure("Unknown action: " + actionName);
        };
    }
    
    private ActionResult set(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            String passwordRaw = (String) input.get("password");
            
            UserId userId = new UserId(userIdRaw);
            Password password = Password.of(passwordRaw != null ? passwordRaw : "");
            
            List<String> errors = password.validate();
            if (!errors.isEmpty()) {
                return new ActionResult.Failure(String.join("; ", errors));
            }
            
            HashedPassword hashedPassword = passwordHasher.hash(password);
            passwordRepository.save(userId, hashedPassword);
            
            logger.debug("Password set for user: {}", userId);
            
            return new ActionResult.Success(Map.of("user", userId.value()));
            
        } catch (Exception e) {
            logger.error("Error setting password", e);
            return new ActionResult.Failure("Failed to set password: " + e.getMessage());
        }
    }
    
    private ActionResult check(Map<String, Object> input) {
        try {
            UUID userIdRaw = (UUID) input.get("user");
            String passwordRaw = (String) input.get("password");
            
            UserId userId = new UserId(userIdRaw);
            Password password = Password.of(passwordRaw != null ? passwordRaw : "");
            
            // Solución: agregar <ActionResult> para especificar el tipo
            return passwordRepository.findByUserId(userId)
                .<ActionResult>map(storedPassword -> {
                    boolean valid = passwordHasher.verify(password, storedPassword);
                    return new ActionResult.Success(Map.of("valid", valid));
                })
                .orElse(new ActionResult.Failure("User has no password set"));
                
        } catch (Exception e) {
            logger.error("Error checking password", e);
            return new ActionResult.Failure("Failed to check password");
        }
    }
    
    private ActionResult validate(Map<String, Object> input) {
        String passwordRaw = (String) input.get("password");
        Password password = Password.of(passwordRaw != null ? passwordRaw : "");
        
        List<String> errors = password.validate();
        
        if (errors.isEmpty()) {
            return new ActionResult.Success(Map.of("valid", true));
        } else {
            return new ActionResult.Failure(String.join("; ", errors));
        }
    }
}