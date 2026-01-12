package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;

/**
 * Command to reload client components.
 * Usage: @reload
 */
public class ReloadCommand extends Command {
    
    public ReloadCommand() {
        super("reload", "Reload client components");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        ChatFeedback.info("Reloading configuration...");
        
        try {
            // Reload config
            Psyop.CONFIG.load();
            ChatFeedback.success("Configuration reloaded");
        } catch (Exception e) {
            ChatFeedback.error("Failed to reload: %s", e.getMessage());
        }
    }
    
    @Override
    public String getUsage() {
        return "@reload";
    }
}
