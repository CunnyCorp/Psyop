package monster.psyop.client.command.exception;

import java.util.List;

/**
 * Exception thrown during command parsing or execution.
 */
public class CommandException extends Exception {
    private final CommandErrorType type;
    private final List<String> suggestions;
    
    public CommandException(CommandErrorType type, String message) {
        super(message);
        this.type = type;
        this.suggestions = null;
    }
    
    public CommandException(CommandErrorType type, String message, List<String> suggestions) {
        super(message);
        this.type = type;
        this.suggestions = suggestions;
    }
    
    public CommandErrorType getType() {
        return type;
    }
    
    public List<String> getSuggestions() {
        return suggestions;
    }
    
    public boolean hasSuggestions() {
        return suggestions != null && !suggestions.isEmpty();
    }
}
