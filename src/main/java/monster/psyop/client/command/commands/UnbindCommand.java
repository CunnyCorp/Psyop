package monster.psyop.client.command.commands;

import imgui.type.ImInt;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;

/**
 * Command to unbind a module's keybind.
 * Usage: @unbind <module>
 */
public class UnbindCommand extends Command {
    
    public UnbindCommand() {
        super("unbind", "Remove a module's keybind");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        module.keybinding.value(new ImInt(-1));
        
        ChatFeedback.success("Unbound %s", module.getLabel());
    }
    
    @Override
    public String getUsage() {
        return "@unbind <module>";
    }
}
