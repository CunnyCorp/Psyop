package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.CommandManager;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.command.util.MacroConfig;

/**
 * Command to manage macros.
 * Usage: @macro add|remove|run|list [name] [command...]
 */
public class MacroCommand extends Command {
    
    public MacroCommand() {
        super("macro", "Manage command macros");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "add" -> {
                requireArgs(args, 3);
                String name = args[1];
                
                // Join remaining args as the command
                StringBuilder sb = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) sb.append(" ");
                    sb.append(args[i]);
                }
                String command = sb.toString();
                
                MacroConfig.get().add(name, command);
                ChatFeedback.success("Added macro '%s': %s", name, command);
            }
            case "remove", "rem", "del" -> {
                requireArgs(args, 2);
                String name = args[1];
                
                if (!MacroConfig.get().exists(name)) {
                    throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                        "Macro not found: " + name);
                }
                
                MacroConfig.get().remove(name);
                ChatFeedback.success("Removed macro '%s'", name);
            }
            case "run" -> {
                requireArgs(args, 2);
                String name = args[1];
                
                String command = MacroConfig.get().get(name);
                if (command == null) {
                    throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                        "Macro not found: " + name);
                }
                
                // Execute the macro command
                CommandManager.get().getParser().execute(command);
            }
            case "list" -> {
                ChatFeedback.info("Macros:");
                var macros = MacroConfig.get().list();
                if (macros.isEmpty()) {
                    ChatFeedback.info("  (none)");
                } else {
                    for (String name : macros) {
                        String command = MacroConfig.get().get(name);
                        ChatFeedback.info("  %s: %s", name, command);
                    }
                }
            }
            default -> throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Unknown subcommand: " + subcommand + " (use add, remove, run, or list)");
        }
    }
    
    @Override
    public String getUsage() {
        return "@macro add|remove|run|list [name] [command...]";
    }
}
