package co.g3a.wysiwid.concepts.user;

import java.util.*;

/**
 * Estado INMUTABLE del Concept User.
 * 
 * Según el paper:
 *   state
 *     users: set U
 *     name: U -> string
 *     email: U -> string
 */
public record UserState(
    Set<UUID> users,
    Map<UUID, String> names,
    Map<UUID, String> emails,
    Map<String, UUID> nameIndex,    // Para unicidad
    Map<String, UUID> emailIndex    // Para unicidad
) {
    
    public static UserState empty() {
        return new UserState(
            Set.of(),
            Map.of(),
            Map.of(),
            Map.of(),
            Map.of()
        );
    }
    
    /**
     * Retorna nuevo estado con usuario agregado.
     */
    public UserState withUser(UUID id, String name, String email) {
        var newUsers = new HashSet<>(users);
        newUsers.add(id);
        
        var newNames = new HashMap<>(names);
        newNames.put(id, name);
        
        var newEmails = new HashMap<>(emails);
        newEmails.put(id, email);
        
        var newNameIndex = new HashMap<>(nameIndex);
        newNameIndex.put(name, id);
        
        var newEmailIndex = new HashMap<>(emailIndex);
        newEmailIndex.put(email, id);
        
        return new UserState(
            Set.copyOf(newUsers),
            Map.copyOf(newNames),
            Map.copyOf(newEmails),
            Map.copyOf(newNameIndex),
            Map.copyOf(newEmailIndex)
        );
    }
    
    /**
     * Retorna nuevo estado sin el usuario.
     */
    public UserState withoutUser(UUID id) {
        if (!users.contains(id)) {
            return this;
        }
        
        var newUsers = new HashSet<>(users);
        newUsers.remove(id);
        
        var newNames = new HashMap<>(names);
        String name = newNames.remove(id);
        
        var newEmails = new HashMap<>(emails);
        String email = newEmails.remove(id);
        
        var newNameIndex = new HashMap<>(nameIndex);
        if (name != null) newNameIndex.remove(name);
        
        var newEmailIndex = new HashMap<>(emailIndex);
        if (email != null) newEmailIndex.remove(email);
        
        return new UserState(
            Set.copyOf(newUsers),
            Map.copyOf(newNames),
            Map.copyOf(newEmails),
            Map.copyOf(newNameIndex),
            Map.copyOf(newEmailIndex)
        );
    }
    
    // Queries
    public boolean hasUser(UUID id) {
        return users.contains(id);
    }
    
    public boolean hasUsername(String name) {
        return nameIndex.containsKey(name);
    }
    
    public boolean hasEmail(String email) {
        return emailIndex.containsKey(email);
    }
    
    public Optional<String> getName(UUID id) {
        return Optional.ofNullable(names.get(id));
    }
    
    public Optional<String> getEmail(UUID id) {
        return Optional.ofNullable(emails.get(id));
    }
    
    public Optional<UUID> findByEmail(String email) {
        return Optional.ofNullable(emailIndex.get(email));
    }
    
    public int count() {
        return users.size();
    }
}