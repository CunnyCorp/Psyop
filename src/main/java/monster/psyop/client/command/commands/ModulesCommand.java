package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.command.util.ResolveResult;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Command to list all modules.
 * Usage: @modules [category]
 */
public class ModulesCommand extends Command {
    
    public ModulesCommand() {
        super("modules", "List all modules");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        if (args.length > 0) {
            // Filter by category
            ResolveResult<Category> result = resolver.resolveCategory(args[0]);
            
            if (result.isNotFound()) {
                throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                    "Category not found: " + args[0]);
            }
            
            if (result.isAmbiguous()) {
                List<String> names = result.matches().stream()
                    .map(c -> c.name)
                    .collect(Collectors.toList());
                throw new CommandException(CommandErrorType.AMBIGUOUS_MATCH,
                    "Ambiguous category: " + args[0] + " (" + String.join(", ", names) + ")",
                    names);
            }
            
            Category category = result.value();
            listCategory(category);
        } else {
            // List all categories
            for (Category category : Categories.INDEX) {
                listCategory(category);
            }
        }
    }
    
    private void listCategory(Category category) {
        List<Module> modules = Psyop.MODULES.getModules(category);
        if (modules.isEmpty()) return;
        
        ChatFeedback.info("=== %s ===", category.name);
        for (Module module : modules) {
            String status = module.active() ? "[ON]" : "[OFF]";
            ChatFeedback.info("  %s %s", status, module.getLabel());
        }
    }
    
    @Override
    public String getUsage() {
        return "@modules [category]";
    }
}
