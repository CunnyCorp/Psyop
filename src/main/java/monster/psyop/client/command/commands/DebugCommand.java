package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;

/**
 * Command for debug information.
 * Usage: @debug modules|memory
 */
public class DebugCommand extends Command {
    
    public DebugCommand() {
        super("debug", "Display debug information");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "modules" -> {
                int total = 0;
                int enabled = 0;
                
                for (Category category : Categories.INDEX) {
                    for (Module module : Psyop.MODULES.getModules(category)) {
                        total++;
                        if (module.active()) enabled++;
                    }
                }
                
                ChatFeedback.info("=== Module Debug ===");
                ChatFeedback.info("Total modules: %d", total);
                ChatFeedback.info("Enabled: %d", enabled);
                ChatFeedback.info("Disabled: %d", total - enabled);
                
                ChatFeedback.info("By category:");
                for (Category category : Categories.INDEX) {
                    int count = Psyop.MODULES.getModules(category).size();
                    if (count > 0) {
                        ChatFeedback.info("  %s: %d", category.name, count);
                    }
                }
            }
            case "memory" -> {
                Runtime runtime = Runtime.getRuntime();
                long maxMemory = runtime.maxMemory() / 1024 / 1024;
                long totalMemory = runtime.totalMemory() / 1024 / 1024;
                long freeMemory = runtime.freeMemory() / 1024 / 1024;
                long usedMemory = totalMemory - freeMemory;
                
                ChatFeedback.info("=== Memory Debug ===");
                ChatFeedback.info("Max: %d MB", maxMemory);
                ChatFeedback.info("Allocated: %d MB", totalMemory);
                ChatFeedback.info("Used: %d MB", usedMemory);
                ChatFeedback.info("Free: %d MB", freeMemory);
            }
            default -> throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Unknown subcommand: " + subcommand + " (use modules or memory)");
        }
    }
    
    @Override
    public String getUsage() {
        return "@debug modules|memory";
    }
}
