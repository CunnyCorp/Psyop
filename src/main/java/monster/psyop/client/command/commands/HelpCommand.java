package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.CommandManager;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.command.util.ResolveResult;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Command to display help information.
 * Usage: @help [command]
 */
public class HelpCommand extends Command {
    
    public HelpCommand() {
        super("help", "Display help information", "?");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        if (args.length == 0) {
            // List all commands
            List<Command> commands = CommandManager.get().getRegistry().getAll();
            ChatFeedback.info("Available commands:");
            for (Command cmd : commands) {
                String aliases = cmd.getAliases().length > 0 
                    ? " (" + String.join(", ", cmd.getAliases()) + ")" 
                    : "";
                ChatFeedback.info("  @%s%s - %s", cmd.getName(), aliases, cmd.getDescription());
            }
            ChatFeedback.info("Use @help <command> for detailed usage");
        } else {
            // Show specific command help
            ResolveResult<Command> result = CommandManager.get().getRegistry().resolve(args[0]);
            
            if (result.isNotFound()) {
                throw new CommandException(CommandErrorType.UNKNOWN_COMMAND,
                    "Unknown command: " + args[0]);
            }
            
            if (result.isAmbiguous()) {
                List<String> names = result.matches().stream()
                    .map(Command::getName)
                    .collect(Collectors.toList());
                throw new CommandException(CommandErrorType.AMBIGUOUS_MATCH,
                    "Ambiguous command: " + args[0] + " (" + String.join(", ", names) + ")",
                    names);
            }
            
            Command cmd = result.value();
            ChatFeedback.info("=== %s ===", cmd.getName());
            ChatFeedback.info("Description: %s", cmd.getDescription());
            ChatFeedback.info("Usage: %s", cmd.getUsage());
            if (cmd.getAliases().length > 0) {
                ChatFeedback.info("Aliases: %s", String.join(", ", cmd.getAliases()));
            }
        }
    }
    
    @Override
    public String getUsage() {
        return "@help [command]";
    }
}
