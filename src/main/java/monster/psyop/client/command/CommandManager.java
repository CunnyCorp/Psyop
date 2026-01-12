package monster.psyop.client.command;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.commands.*;
import monster.psyop.client.command.util.AbbreviationResolver;

/**
 * Central coordinator for the command system.
 * Manages command registration, parsing, and execution.
 */
public class CommandManager {
    public static final String PREFIX = "@";
    
    private static CommandManager INSTANCE;
    
    private final CommandRegistry registry;
    private final CommandParser parser;
    private final AbbreviationResolver resolver;
    
    private CommandManager() {
        this.registry = new CommandRegistry();
        this.parser = new CommandParser(registry);
        this.resolver = new AbbreviationResolver();
    }
    
    /**
     * Gets the singleton instance.
     */
    public static CommandManager get() {
        if (INSTANCE == null) {
            INSTANCE = new CommandManager();
        }
        return INSTANCE;
    }
    
    /**
     * Initializes the command system and registers all commands.
     */
    public void init() {
        Psyop.LOG.info("Initializing command system...");
        
        // Module control commands
        registry.register(new ToggleCommand());
        registry.register(new EnableCommand());
        registry.register(new DisableCommand());
        
        // Module information commands
        registry.register(new InfoCommand());
        registry.register(new ModulesCommand());
        registry.register(new SearchCommand());
        
        // Settings commands
        registry.register(new SetCommand());
        registry.register(new SettingsCommand());
        registry.register(new ResetCommand());
        
        // Keybind commands
        registry.register(new BindCommand());
        registry.register(new UnbindCommand());
        registry.register(new BindsCommand());
        
        // Friend/Enemy commands
        registry.register(new FriendCommand());
        registry.register(new EnemyCommand());
        
        // Configuration commands
        registry.register(new ConfigCommand());
        
        // Utility commands
        registry.register(new HelpCommand());
        registry.register(new SayCommand());
        registry.register(new ClearCommand());
        registry.register(new CoordsCommand());
        registry.register(new ServerCommand());
        
        // Movement commands
        registry.register(new ClipCommand());
        registry.register(new VClipCommand());
        registry.register(new HClipCommand());
        
        // Macro commands
        registry.register(new MacroCommand());
        
        // Debug commands
        registry.register(new DebugCommand());
        registry.register(new ReloadCommand());
        
        Psyop.LOG.info("Command system initialized with {} commands", registry.size());
    }
    
    /**
     * Handles a chat message, checking if it's a command.
     * @param message The chat message
     * @return true if the message was a command and was handled, false otherwise
     */
    public boolean handleChat(String message) {
        if (message == null || !message.startsWith(PREFIX)) {
            return false;
        }
        
        // Strip prefix and execute
        String commandInput = message.substring(PREFIX.length());
        parser.execute(commandInput);
        return true;
    }
    
    /**
     * Checks if a message is a command (starts with prefix).
     */
    public boolean isCommand(String message) {
        return message != null && message.startsWith(PREFIX);
    }
    
    public CommandRegistry getRegistry() {
        return registry;
    }
    
    public CommandParser getParser() {
        return parser;
    }
    
    public AbbreviationResolver getResolver() {
        return resolver;
    }
}
