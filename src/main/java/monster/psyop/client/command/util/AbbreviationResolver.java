package monster.psyop.client.command.util;

import monster.psyop.client.Psyop;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;
import monster.psyop.client.framework.modules.settings.Setting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Handles prefix-based matching with ambiguity detection for command resolution.
 */
public class AbbreviationResolver {
    
    /**
     * Resolves an input string against a collection of candidates using prefix matching.
     * 
     * @param input The input string to resolve
     * @param candidates The collection of candidates to match against
     * @param nameExtractor Function to extract the name from a candidate
     * @param <T> The type of candidate
     * @return ResolveResult containing the resolved value, all matches, and status
     */
    public <T> ResolveResult<T> resolve(String input, Collection<T> candidates, Function<T, String> nameExtractor) {
        if (input == null || input.isEmpty()) {
            return new ResolveResult<>(null, List.of(), ResolveStatus.NOT_FOUND);
        }
        
        String lowerInput = input.toLowerCase();
        List<T> matches = new ArrayList<>();
        T exactMatch = null;
        
        for (T candidate : candidates) {
            String name = nameExtractor.apply(candidate);
            if (name == null) continue;
            
            String lowerName = name.toLowerCase();
            
            // Check for exact match first
            if (lowerName.equals(lowerInput)) {
                exactMatch = candidate;
            }
            
            // Check for prefix match
            if (lowerName.startsWith(lowerInput)) {
                matches.add(candidate);
            }
        }
        
        // If we have an exact match, return it
        if (exactMatch != null) {
            return new ResolveResult<>(exactMatch, matches, ResolveStatus.EXACT);
        }
        
        // Determine status based on match count
        if (matches.isEmpty()) {
            return new ResolveResult<>(null, matches, ResolveStatus.NOT_FOUND);
        } else if (matches.size() == 1) {
            return new ResolveResult<>(matches.get(0), matches, ResolveStatus.UNIQUE);
        } else {
            return new ResolveResult<>(null, matches, ResolveStatus.AMBIGUOUS);
        }
    }
    
    /**
     * Resolves a module name using abbreviation matching.
     * Matches against both the internal name (grim-bunny-hop) and label (GrimBunnyHop).
     * 
     * @param input The module name or abbreviation
     * @return ResolveResult for the module
     */
    public ResolveResult<Module> resolveModule(String input) {
        if (input == null || input.isEmpty()) {
            return new ResolveResult<>(null, List.of(), ResolveStatus.NOT_FOUND);
        }
        
        List<Module> allModules = new ArrayList<>();
        for (Category category : Categories.INDEX) {
            allModules.addAll(Psyop.MODULES.getModules(category));
        }
        
        String lowerInput = input.toLowerCase();
        List<Module> matches = new ArrayList<>();
        Module exactMatch = null;
        
        for (Module module : allModules) {
            String name = module.name.toLowerCase();
            String label = module.getLabel().toLowerCase();
            
            // Check for exact match first (either name or label)
            if (name.equals(lowerInput) || label.equals(lowerInput)) {
                exactMatch = module;
            }
            
            // Check for prefix match on either name or label
            if (name.startsWith(lowerInput) || label.startsWith(lowerInput)) {
                if (!matches.contains(module)) {
                    matches.add(module);
                }
            }
        }
        
        // If we have an exact match, return it
        if (exactMatch != null) {
            return new ResolveResult<>(exactMatch, matches, ResolveStatus.EXACT);
        }
        
        // Determine status based on match count
        if (matches.isEmpty()) {
            return new ResolveResult<>(null, matches, ResolveStatus.NOT_FOUND);
        } else if (matches.size() == 1) {
            return new ResolveResult<>(matches.get(0), matches, ResolveStatus.UNIQUE);
        } else {
            return new ResolveResult<>(null, matches, ResolveStatus.AMBIGUOUS);
        }
    }
    
    /**
     * Resolves a category name using abbreviation matching.
     * 
     * @param input The category name or abbreviation
     * @return ResolveResult for the category
     */
    public ResolveResult<Category> resolveCategory(String input) {
        return resolve(input, Categories.INDEX, c -> c.name);
    }
    
    /**
     * Resolves a setting name within a module using abbreviation matching.
     * 
     * @param module The module containing the settings
     * @param input The setting name or abbreviation
     * @return ResolveResult for the setting
     */
    public ResolveResult<Setting<?, ?>> resolveSetting(Module module, String input) {
        List<Setting<?, ?>> allSettings = new ArrayList<>();
        module.getGroupedSettings().forEach(group -> allSettings.addAll(group.getRaw()));
        return resolve(input, allSettings, s -> s.name);
    }
}
