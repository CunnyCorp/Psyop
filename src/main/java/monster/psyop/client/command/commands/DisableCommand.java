package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;

/**
 * Command to disable a module.
 * Usage: @disable <module>
 */
public class DisableCommand extends Command {
    
    public DisableCommand() {
        super("disable", "Disable a module");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        module.active(false);
        ChatFeedback.success("%s disabled", module.getLabel());
    }
    
    @Override
    public String getUsage() {
        return "@disable <module>";
    }
}
