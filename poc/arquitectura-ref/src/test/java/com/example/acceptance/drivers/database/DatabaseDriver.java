package com.example.acceptance.drivers.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Protocol Driver para acceso directo a base de datos.
 * 
 * Usado para:
 * - Verificar estado después de operaciones
 * - Setup de datos de prueba
 * - Limpieza entre tests
 */
public class DatabaseDriver {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseDriver.class);
    
    private final JdbcTemplate jdbcTemplate;
    
    public DatabaseDriver(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    // === User Operations ===
    
    public boolean userExists(UUID userId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE id = ?",
            Integer.class,
            userId
        );
        return count != null && count > 0;
    }
    
    public boolean userExistsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE username = ?",
            Integer.class,
            username
        );
        return count != null && count > 0;
    }
    
    public boolean userExistsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE email = ?",
            Integer.class,
            email
        );
        return count != null && count > 0;
    }
    
    public Optional<Map<String, Object>> findUserById(UUID userId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
            "SELECT * FROM users WHERE id = ?",
            userId
        );
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
    
    public Optional<Map<String, Object>> findUserByEmail(String email) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
            "SELECT * FROM users WHERE email = ?",
            email
        );
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
    
    public long countUsers() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        return count != null ? count : 0;
    }
    
    // === Password Operations ===
    
    public boolean passwordExistsForUser(UUID userId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM passwords WHERE user_id = ?",
            Integer.class,
            userId
        );
        return count != null && count > 0;
    }
    
    // === Cleanup ===
    
    public void clearAllTables() {
        logger.debug("Clearing all tables");
        
        // Orden importante por foreign keys
        jdbcTemplate.execute("TRUNCATE TABLE passwords CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
        
        logger.debug("All tables cleared");
    }
    
    public void deleteUser(UUID userId) {
        jdbcTemplate.update("DELETE FROM passwords WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);
    }
}