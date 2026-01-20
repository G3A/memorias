package com.example.acceptance.drivers.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

/**
 * Protocol Driver para verificar emails via Mailhog API.
 * 
 * Mailhog captura todos los emails enviados y los expone via HTTP API.
 */
public class EmailDriver {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailDriver.class);
    
    private final String mailhogApiUrl;
    private final RestTemplate restTemplate;
    
    public EmailDriver(String mailhogEndpoint) {
        this.mailhogApiUrl = mailhogEndpoint + "/api/v2";
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * Verifica que se haya enviado un email a la dirección especificada.
     */
    public boolean wasEmailSentTo(String emailAddress) {
        return findEmailTo(emailAddress).isPresent();
    }
    
    /**
     * Espera hasta que llegue un email a la dirección especificada.
     */
    public void waitForEmailTo(String emailAddress) {
        await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(500, TimeUnit.MILLISECONDS)
            .until(() -> wasEmailSentTo(emailAddress));
    }
    
    /**
     * Busca un email enviado a la dirección especificada.
     */
    @SuppressWarnings("unchecked")
    public Optional<EmailMessage> findEmailTo(String emailAddress) {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                mailhogApiUrl + "/messages",
                Map.class
            );
            
            if (response == null) {
                return Optional.empty();
            }
            
            List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
            
            if (items == null) {
                return Optional.empty();
            }
            
            return items.stream()
                .filter(item -> emailMatchesRecipient(item, emailAddress))
                .findFirst()
                .map(this::toEmailMessage);
                
        } catch (Exception e) {
            logger.warn("Error fetching emails from Mailhog", e);
            return Optional.empty();
        }
    }
    
    /**
     * Verifica que se haya enviado un email con el asunto especificado.
     */
    public boolean wasEmailSentWithSubject(String emailAddress, String subjectContains) {
        return findEmailTo(emailAddress)
            .map(email -> email.subject().contains(subjectContains))
            .orElse(false);
    }
    
    /**
     * Limpia todos los emails capturados.
     */
    public void clearAllEmails() {
        try {
            restTemplate.delete(mailhogApiUrl.replace("/v2", "/v1") + "/messages");
            logger.debug("All emails cleared from Mailhog");
        } catch (Exception e) {
            logger.warn("Error clearing emails from Mailhog", e);
        }
    }
    
    public long countEmails() {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                mailhogApiUrl + "/messages",
                Map.class
            );
            
            if (response == null) {
                return 0;
            }
            
            return ((Number) response.getOrDefault("total", 0)).longValue();
        } catch (Exception e) {
            return 0;
        }
    }
    
    @SuppressWarnings("unchecked")
    private boolean emailMatchesRecipient(Map<String, Object> item, String emailAddress) {
        Map<String, Object> content = (Map<String, Object>) item.get("Content");
        if (content == null) return false;
        
        Map<String, Object> headers = (Map<String, Object>) content.get("Headers");
        if (headers == null) return false;
        
        List<String> toList = (List<String>) headers.get("To");
        if (toList == null) return false;
        
        return toList.stream()
            .anyMatch(to -> to.contains(emailAddress));
    }
    
    @SuppressWarnings("unchecked")
    private EmailMessage toEmailMessage(Map<String, Object> item) {
        Map<String, Object> content = (Map<String, Object>) item.get("Content");
        Map<String, Object> headers = (Map<String, Object>) content.get("Headers");
        
        List<String> toList = (List<String>) headers.get("To");
        List<String> subjectList = (List<String>) headers.get("Subject");
        
        return new EmailMessage(
            toList != null && !toList.isEmpty() ? toList.get(0) : "",
            subjectList != null && !subjectList.isEmpty() ? subjectList.get(0) : "",
            (String) content.get("Body")
        );
    }
    
    public record EmailMessage(String to, String subject, String body) {}
}