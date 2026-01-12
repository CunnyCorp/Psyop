package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;

/**
 * Command to enable a module.
 * Usage: @enable <module>
 */
public class EnableCommand extends Command {
    
    public EnableCommand() {
        super("enable", "Enable a module");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        module.active(true);
        ChatFeedback.success("%s enabled", module.getLabel());
    }
    
    @Override
    public String getUsage() {
        return "@enable <module>";
    }
}
