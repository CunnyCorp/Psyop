package monster.psyop.client.command;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.util.AbbreviationResolver;
import monster.psyop.client.command.util.ResolveResult;

import java.util.*;

/**
 * Registry that stores and manages all available commands.
 */
public class CommandRegistry {
    private final Map<String, Command> commands = new HashMap<>();
    private final Map<String, Command> aliases = new HashMap<>();
    private final AbbreviationResolver resolver = new AbbreviationResolver();
    
    /**
     * Registers a command with the registry.
     * @param command The command to register
     * @return true if registration was successful, false if duplicate
     */
    public boolean register(Command command) {
        String name = command.getName().toLowerCase();
        
        // Check for duplicate name
        if (commands.containsKey(name) || aliases.containsKey(name)) {
            Psyop.LOG.warn("Duplicate command name: {}", name);
            return false;
        }
        
        // Check for duplicate aliases
        for (String alias : command.getAliases()) {
            String lowerAlias = alias.toLowerCase();
            if (commands.containsKey(lowerAlias) || aliases.containsKey(lowerAlias)) {
                Psyop.LOG.warn("Duplicate command alias: {}", lowerAlias);
                return false;
            }
        }
        
        // Register command
        commands.put(name, command);
        
        // Register aliases
        for (String alias : command.getAliases()) {
            aliases.put(alias.toLowerCase(), command);
        }
        
        Psyop.LOG.info("Registered command: {} (aliases: {})", name, 
            String.join(", ", command.getAliases()));
        return true;
    }
    
    /**
     * Gets a command by exact name or alias.
     */
    public Command get(String name) {
        String lower = name.toLowerCase();
        Command cmd = commands.get(lower);
        if (cmd != null) return cmd;
        return aliases.get(lower);
    }
    
    /**
     * Gets all registered commands.
     */
    public List<Command> getAll() {
        return new ArrayList<>(commands.values());
    }
    
    /**
     * Gets all command names (not including aliases).
     */
    public List<String> getAllNames() {
        return new ArrayList<>(commands.keySet());
    }
    
    /**
     * Gets all command names and aliases.
     */
    public List<String> getAllNamesAndAliases() {
        List<String> all = new ArrayList<>(commands.keySet());
        all.addAll(aliases.keySet());
        return all;
    }
    
    /**
     * Resolves a command using abbreviation matching.
     */
    public ResolveResult<Command> resolve(String input) {
        // First try exact match
        Command exact = get(input);
        if (exact != null) {
            return new ResolveResult<>(exact, List.of(exact), 
                monster.psyop.client.command.util.ResolveStatus.EXACT);
        }
        
        // Try abbreviation matching against all names and aliases
        List<String> allNames = getAllNamesAndAliases();
        ResolveResult<String> nameResult = resolver.resolve(input, allNames, s -> s);
        
        if (nameResult.isSuccess()) {
            Command cmd = get(nameResult.value());
            return new ResolveResult<>(cmd, List.of(cmd), nameResult.status());
        }
        
        if (nameResult.isAmbiguous()) {
            // Get unique commands from ambiguous matches
            Set<Command> uniqueCommands = new LinkedHashSet<>();
            for (String name : nameResult.matches()) {
                Command cmd = get(name);
                if (cmd != null) uniqueCommands.add(cmd);
            }
            return new ResolveResult<>(null, new ArrayList<>(uniqueCommands), 
                monster.psyop.client.command.util.ResolveStatus.AMBIGUOUS);
        }
        
        return new ResolveResult<>(null, List.of(), 
            monster.psyop.client.command.util.ResolveStatus.NOT_FOUND);
    }
    
    /**
     * Returns the number of registered commands.
     */
    public int size() {
        return commands.size();
    }
}
