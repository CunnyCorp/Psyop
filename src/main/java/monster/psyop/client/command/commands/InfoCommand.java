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
 * Command to display module information.
 * Usage: @info <module>
 */
public class InfoCommand extends Command {
    
    public InfoCommand() {
        super("info", "Display module information");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Module module = parseModule(args[0]);
        
        ChatFeedback.info("=== %s ===", module.getLabel());
        ChatFeedback.info("Status: %s", module.active() ? "Enabled" : "Disabled");
        ChatFeedback.info("Category: %s", module.category.name);
        
        // Display keybind
        int keybind = module.keybinding.value().get();
        if (keybind != -1) {
            ChatFeedback.info("Keybind: %s", getKeyName(keybind));
        } else {
            ChatFeedback.info("Keybind: None");
        }
        
        // Display settings
        ChatFeedback.info("Settings:");
        for (GroupedSettings group : module.getGroupedSettings()) {
            for (Setting<?, ?> setting : group.getRaw()) {
                if (!setting.isVisible()) continue;
                String value = formatSettingValue(setting.value());
                ChatFeedback.info("  %s: %s", setting.label(), value);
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
    
    private String getKeyName(int keyCode) {
        // Basic key name mapping
        if (keyCode >= 65 && keyCode <= 90) {
            return String.valueOf((char) keyCode);
        }
        return "Key " + keyCode;
    }
    
    @Override
    public String getUsage() {
        return "@info <module>";
    }
}
