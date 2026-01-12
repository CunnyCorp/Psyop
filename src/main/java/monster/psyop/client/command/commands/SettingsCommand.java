package monster.psyop.client.command.commands;

import imgui.type.ImBoolean;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;
import monster.psyop.client.framework.modules.settings.GroupedSettings;
import monster.psyop.client.framework.modules.settings.Setting;

/**
 * Command to list module settings.
 * Usage: @settings <module>
 */
public class SettingsCommand extends Command {
    
    public SettingsCommand() {
        super("settings", "List module settings");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        
        ChatFeedback.info("Settings for %s:", module.getLabel());
        
        for (GroupedSettings group : module.getGroupedSettings()) {
            boolean hasVisibleSettings = false;
            for (Setting<?, ?> setting : group.getRaw()) {
                if (setting.isVisible()) {
                    hasVisibleSettings = true;
                    break;
                }
            }
            
            if (!hasVisibleSettings) continue;
            
            ChatFeedback.info("  [%s]", group.getLabel());
            for (Setting<?, ?> setting : group.getRaw()) {
                if (!setting.isVisible()) continue;
                String value = formatSettingValue(setting.value());
                ChatFeedback.info("    %s: %s", setting.label(), value);
            }
        }
    }
    
    private String formatSettingValue(Object value) {
        if (value instanceof ImBoolean) {
            return ((ImBoolean) value).get() ? "true" : "false";
        } else if (value instanceof ImInt) {
            return String.valueOf(((ImInt) value).get());
        } else if (value instanceof ImFloat) {
            return String.valueOf(((ImFloat) value).get());
        } else if (value instanceof Boolean) {
            return value.toString();
        }
        return String.valueOf(value);
    }
    
    @Override
    public String getUsage() {
        return "@settings <module>";
    }
}
