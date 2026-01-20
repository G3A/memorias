package com.example.features.registration.infrastructure.api;

import com.example.features.registration.application.concepts.PasswordConcept;
import com.example.features.registration.application.concepts.UserConcept;
import com.example.shared.domain.ActionResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class RegistrationController {
    
    private final UserConcept userConcept;
    private final PasswordConcept passwordConcept;
    
    public RegistrationController(UserConcept userConcept, PasswordConcept passwordConcept) {
        this.userConcept = userConcept;
        this.passwordConcept = passwordConcept;
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegistrationRequest request) {
        UUID userId = UUID.randomUUID();
        
        // Validar password primero
        ActionResult passwordValidation = passwordConcept.execute("validate", Map.of(
            "password", request.password() != null ? request.password() : ""
        ));
        
        if (!passwordValidation.isSuccess()) {
            return ResponseEntity
                .badRequest()
                .body(errorResponse(passwordValidation));
        }
        
        // Registrar usuario
        Map<String, Object> userInput = new HashMap<>();
        userInput.put("user", userId);
        userInput.put("name", request.username());
        userInput.put("email", request.email());
        
        ActionResult userResult = userConcept.execute("register", userInput);
        
        if (!userResult.isSuccess()) {
            return userResult.asFailure()
                .map(f -> {
                    HttpStatus status = f.error().contains("already exists") 
                        ? HttpStatus.CONFLICT 
                        : HttpStatus.BAD_REQUEST;
                    return ResponseEntity.status(status).body(errorResponse(userResult));
                })
                .orElse(ResponseEntity.badRequest().build());
        }
        
        // Establecer password
        ActionResult passwordResult = passwordConcept.execute("set", Map.of(
            "user", userId,
            "password", request.password()
        ));
        
        if (!passwordResult.isSuccess()) {
            // Compensar: eliminar usuario
            userConcept.execute("delete", Map.of("user", userId));
            return ResponseEntity
                .badRequest()
                .body(errorResponse(passwordResult));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", userId.toString());
        response.put("username", request.username());
        response.put("email", request.email());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    private Map<String, Object> errorResponse(ActionResult result) {
        Map<String, Object> response = new HashMap<>();
        result.asFailure().ifPresent(f -> response.put("error", f.error()));
        return response;
    }
    
    public record RegistrationRequest(String username, String email, String password) {}
}