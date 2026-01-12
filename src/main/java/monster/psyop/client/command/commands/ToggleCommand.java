package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;

/**
 * Command to toggle modules on/off.
 * Usage: @toggle <module> [on|off]
 * Alias: @t
 */
public class ToggleCommand extends Command {
    
    public ToggleCommand() {
        super("toggle", "Toggle a module on or off", "t");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        
        if (args.length >= 2) {
            // Explicit state
            String state = args[1].toLowerCase();
            if (state.equals("on") || state.equals("true") || state.equals("1")) {
                module.active(true);
                ChatFeedback.success("%s enabled", module.getLabel());
            } else if (state.equals("off") || state.equals("false") || state.equals("0")) {
                module.active(false);
                ChatFeedback.success("%s disabled", module.getLabel());
            } else {
                // Toggle
                module.active(!module.active());
                ChatFeedback.success("%s %s", module.getLabel(), module.active() ? "enabled" : "disabled");
            }
        } else {
            // Toggle
            module.active(!module.active());
            ChatFeedback.success("%s %s", module.getLabel(), module.active() ? "enabled" : "disabled");
        }
    }
    
    @Override
    public String getUsage() {
        return "@toggle <module> [on|off]";
    }
}
