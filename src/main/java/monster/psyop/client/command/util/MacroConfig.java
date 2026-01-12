package monster.psyop.client.command.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Storage for command macros.
 */
public class MacroConfig {
    private static MacroConfig INSTANCE;
    
    private final Map<String, String> macros = new HashMap<>();
    
    public static MacroConfig get() {
        if (INSTANCE == null) {
            INSTANCE = new MacroConfig();
        }
        return INSTANCE;
    }
    
    /**
     * Adds a macro.
     */
    public void add(String name, String command) {
        macros.put(name.toLowerCase(), command);
    }
    
    /**
     * Removes a macro.
     */
    public void remove(String name) {
        macros.remove(name.toLowerCase());
    }
    
    /**
     * Gets a macro command by name.
     */
    public String get(String name) {
        return macros.get(name.toLowerCase());
    }
    
    /**
     * Checks if a macro exists.
     */
    public boolean exists(String name) {
        return macros.containsKey(name.toLowerCase());
    }
    
    /**
     * Lists all macro names.
     */
    public Set<String> list() {
        return macros.keySet();
    }
    
    /**
     * Clears all macros.
     */
    public void clear() {
        macros.clear();
    }
    
    /**
     * Gets the underlying map (for serialization).
     */
    public Map<String, String> getMacros() {
        return macros;
    }
}
