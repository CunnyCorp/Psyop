package monster.psyop.client.command;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.command.util.ResolveResult;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Parses and executes chat commands.
 */
public class CommandParser {
    private final CommandRegistry registry;
    
    public CommandParser(CommandRegistry registry) {
        this.registry = registry;
    }
    
    /**
     * Result of parsing a command.
     */
    public record ParseResult(
        Command command,
        String[] args,
        ParseStatus status,
        String errorMessage,
        List<String> suggestions
    ) {}
    
    /**
     * Status of command parsing.
     */
    public enum ParseStatus {
        SUCCESS,
        UNKNOWN_COMMAND,
        AMBIGUOUS_COMMAND,
        PARSE_ERROR,
        EMPTY_INPUT
    }
    
    /**
     * Parses a command string into a ParseResult.
     * @param input The command string (without the @ prefix)
     */
    public ParseResult parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new ParseResult(null, new String[0], ParseStatus.EMPTY_INPUT,
                "No command specified", null);
        }
        
        // Tokenize by whitespace
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length == 0) {
            return new ParseResult(null, new String[0], ParseStatus.EMPTY_INPUT,
                "No command specified", null);
        }
        
        // Resolve command name (case-insensitive)
        String commandName = tokens[0].toLowerCase();
        ResolveResult<Command> result = registry.resolve(commandName);
        
        if (result.isNotFound()) {
            return new ParseResult(null, new String[0], ParseStatus.UNKNOWN_COMMAND,
                "Unknown command: " + tokens[0], null);
        }
        
        if (result.isAmbiguous()) {
            List<String> names = result.matches().stream()
                .map(Command::getName)
                .collect(Collectors.toList());
            return new ParseResult(null, new String[0], ParseStatus.AMBIGUOUS_COMMAND,
                "Ambiguous command: " + tokens[0] + " (" + String.join(", ", names) + ")",
                names);
        }
        
        // Extract arguments
        String[] args = tokens.length > 1 
            ? Arrays.copyOfRange(tokens, 1, tokens.length)
            : new String[0];
        
        return new ParseResult(result.value(), args, ParseStatus.SUCCESS, null, null);
    }
    
    /**
     * Parses and executes a command string.
     * @param input The command string (without the @ prefix)
     */
    public void execute(String input) {
        try {
            ParseResult result = parse(input);
            
            switch (result.status()) {
                case EMPTY_INPUT:
                    ChatFeedback.info("Type @help for a list of commands");
                    return;
                    
                case UNKNOWN_COMMAND:
                    ChatFeedback.error(result.errorMessage());
                    return;
                    
                case AMBIGUOUS_COMMAND:
                    ChatFeedback.error(result.errorMessage());
                    return;
                    
                case SUCCESS:
                    result.command().execute(result.args());
                    break;
            }
        } catch (CommandException e) {
            ChatFeedback.error(e.getMessage());
            if (e.hasSuggestions()) {
                ChatFeedback.info("Did you mean: " + String.join(", ", e.getSuggestions()));
            }
        } catch (Exception e) {
            Psyop.LOG.error("Command execution failed", e);
            ChatFeedback.error("An unexpected error occurred");
        }
    }
}
