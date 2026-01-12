package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;
import monster.psyop.client.framework.modules.settings.GroupedSettings;
import monster.psyop.client.framework.modules.settings.Setting;

/**
 * Command to reset module settings to defaults.
 * Usage: @reset <module> [setting]
 */
public class ResetCommand extends Command {
    
    public ResetCommand() {
        super("reset", "Reset module settings to defaults");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        
        if (args.length >= 2) {
            // Reset specific setting
            Setting<?, ?> setting = parseSetting(module, args[1]);
            setting.resetToDefault();
            ChatFeedback.success("Reset %s.%s to default", module.getLabel(), setting.label());
        } else {
            // Reset all settings
            int count = 0;
            for (GroupedSettings group : module.getGroupedSettings()) {
                for (Setting<?, ?> setting : group.getRaw()) {
                    if (setting.canReset()) {
                        setting.resetToDefault();
                        count++;
                    }
                }
            }
            ChatFeedback.success("Reset %d settings for %s to defaults", count, module.getLabel());
        }
    }
    
    @Override
    public String getUsage() {
        return "@reset <module> [setting]";
    }
}
