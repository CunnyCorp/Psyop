package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;
import monster.psyop.client.framework.modules.settings.Setting;

/**
 * Command to set module settings.
 * Usage: @set <module> <setting> <value>
 * Alias: @s
 */
public class SetCommand extends Command {
    
    public SetCommand() {
        super("set", "Set a module setting value", "s");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 3);
        
        Module module = parseModule(args[0]);
        Setting<?, ?> setting = parseSetting(module, args[1]);
        
        // Join remaining args for string values
        String value = args[2];
        if (args.length > 3) {
            StringBuilder sb = new StringBuilder(args[2]);
            for (int i = 3; i < args.length; i++) {
                sb.append(" ").append(args[i]);
            }
            value = sb.toString();
        }
        
        setSettingValue(setting, value);
        ChatFeedback.success("Set %s.%s to %s", module.getLabel(), setting.label(), value);
    }
    
    @Override
    public String getUsage() {
        return "@set <module> <setting> <value>";
    }
}
