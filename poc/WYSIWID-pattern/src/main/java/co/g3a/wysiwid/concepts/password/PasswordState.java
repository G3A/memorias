package co.g3a.wysiwid.concepts.password;

import java.util.*;

/**
 * Estado INMUTABLE del Concept Password.
 * 
 * state
 *   password: U -> string (hash)
 *   salt: U -> string
 */
public record PasswordState(
    Map<UUID, String> hashes,
    Map<UUID, String> salts
) {
    
    public static PasswordState empty() {
        return new PasswordState(Map.of(), Map.of());
    }
    
    public PasswordState withPassword(UUID userId, String hash, String salt) {
        var newHashes = new HashMap<>(hashes);
        newHashes.put(userId, hash);
        
        var newSalts = new HashMap<>(salts);
        newSalts.put(userId, salt);
        
        return new PasswordState(
            Map.copyOf(newHashes),
            Map.copyOf(newSalts)
        );
    }
    
    public PasswordState withoutPassword(UUID userId) {
        var newHashes = new HashMap<>(hashes);
        newHashes.remove(userId);
        
        var newSalts = new HashMap<>(salts);
        newSalts.remove(userId);
        
        return new PasswordState(
            Map.copyOf(newHashes),
            Map.copyOf(newSalts)
        );
    }
    
    public boolean hasPassword(UUID userId) {
        return hashes.containsKey(userId);
    }
    
    public Optional<String> getHash(UUID userId) {
        return Optional.ofNullable(hashes.get(userId));
    }
    
    public Optional<String> getSalt(UUID userId) {
        return Optional.ofNullable(salts.get(userId));
    }
}