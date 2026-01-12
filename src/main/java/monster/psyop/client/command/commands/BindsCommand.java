package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.gui.utility.KeyUtils;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;

import java.util.ArrayList;
import java.util.List;

/**
 * Command to list all module keybinds.
 * Usage: @binds
 */
public class BindsCommand extends Command {
    
    public BindsCommand() {
        super("binds", "List all module keybinds");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        List<Module> boundModules = new ArrayList<>();
        
        for (Category category : Categories.INDEX) {
            for (Module module : Psyop.MODULES.getModules(category)) {
                int keybind = module.keybinding.value().get();
                if (keybind != -1) {
                    boundModules.add(module);
                }
            }
        }
        
        if (boundModules.isEmpty()) {
            ChatFeedback.info("No modules have keybinds set");
            return;
        }
        
        ChatFeedback.info("Module keybinds:");
        for (Module module : boundModules) {
            int keyCode = module.keybinding.value().get();
            String keyName = KeyUtils.getTranslation(keyCode);
            ChatFeedback.info("  %s: %s", module.getLabel(), keyName.toUpperCase());
        }
    }
    
    @Override
    public String getUsage() {
        return "@binds";
    }
}
