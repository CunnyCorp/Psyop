package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;

import java.util.ArrayList;
import java.util.List;

/**
 * Command to search modules by name.
 * Usage: @search <query>
 */
public class SearchCommand extends Command {
    
    public SearchCommand() {
        super("search", "Search modules by name");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String query = args[0].toLowerCase();
        List<Module> matches = new ArrayList<>();
        
        // Search all modules
        for (Category category : Categories.INDEX) {
            for (Module module : Psyop.MODULES.getModules(category)) {
                if (module.name.toLowerCase().contains(query) ||
                    module.getLabel().toLowerCase().contains(query)) {
                    matches.add(module);
                }
            }
        }
        
        if (matches.isEmpty()) {
            ChatFeedback.info("No modules found matching '%s'", args[0]);
            return;
        }
        
        ChatFeedback.info("Found %d module(s) matching '%s':", matches.size(), args[0]);
        for (Module module : matches) {
            String status = module.active() ? "[ON]" : "[OFF]";
            ChatFeedback.info("  %s %s (%s)", status, module.getLabel(), module.category.name);
        }
    }
    
    @Override
    public String getUsage() {
        return "@search <query>";
    }
}
