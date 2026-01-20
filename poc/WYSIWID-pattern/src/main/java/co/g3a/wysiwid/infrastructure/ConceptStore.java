package co.g3a.wysiwid.infrastructure;


import co.g3a.wysiwid.concepts.password.PasswordState;
import co.g3a.wysiwid.concepts.user.UserState;

/**
 * IMPERATIVE SHELL: Aquí está el I/O.
 * 
 * En producción, esto persistiría en DB.
 * Para desarrollo/testing, mantiene en memoria.
 */
public class ConceptStore {
    
    private UserState userState = UserState.empty();
    private PasswordState passwordState = PasswordState.empty();
    
    // User state
    public UserState getUserState() {
        return userState;
    }
    
    public void setUserState(UserState state) {
        this.userState = state;
        // En producción: persistir a DB
    }
    
    // Password state
    public PasswordState getPasswordState() {
        return passwordState;
    }
    
    public void setPasswordState(PasswordState state) {
        this.passwordState = state;
        // En producción: persistir a DB
    }
    
    // Para tests
    public void reset() {
        this.userState = UserState.empty();
        this.passwordState = PasswordState.empty();
    }
}