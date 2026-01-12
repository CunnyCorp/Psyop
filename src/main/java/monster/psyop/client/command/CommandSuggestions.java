package monster.psyop.client.command;

import monster.psyop.client.Psyop;
import monster.psyop.client.framework.modules.Categories;
import monster.psyop.client.framework.modules.Category;
import monster.psyop.client.framework.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles command suggestions and visual feedback when typing commands.
 */
public class CommandSuggestions {
    private static final int HIGHLIGHT_COLOR = 0xFF9B59B6; // Purple outline
    private static final int SUGGESTION_BG = 0xE0000000;   // Dark background
    private static final int SUGGESTION_SELECTED = 0xFF9B59B6; // Purple selected
    private static final int SUGGESTION_TEXT = 0xFFFFFFFF;  // White text
    private static final int SUGGESTION_TEXT_DIM = 0xFFAAAAAA; // Gray text
    
    private final ChatScreen screen;
    private final EditBox input;
    private final Minecraft mc;
    
    private final List<String> suggestions = new ArrayList<>();
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private boolean isCommandMode = false;
    private String currentInput = "";
    
    private static final int MAX_VISIBLE = 10;
    private static final int SUGGESTION_HEIGHT = 12;
    
    public CommandSuggestions(ChatScreen screen, EditBox input) {
        this.screen = screen;
        this.input = input;
        this.mc = Minecraft.getInstance();
    }
    
    public void updateSuggestions(String text) {
        if (text == null) text = "";
        currentInput = text;
        isCommandMode = text.startsWith(CommandManager.PREFIX);
        suggestions.clear();
        selectedIndex = 0;
        scrollOffset = 0;
        
        if (!isCommandMode) return;
        
        try {
            String afterPrefix = text.substring(CommandManager.PREFIX.length());
            String[] parts = afterPrefix.split("\\s+", -1);
            
            if (parts.length == 0 || (parts.length == 1 && !afterPrefix.endsWith(" "))) {
                // Suggest commands
                String partial = parts.length > 0 ? parts[0].toLowerCase() : "";
                CommandRegistry registry = CommandManager.get().getRegistry();
                if (registry != null) {
                    for (Command cmd : registry.getAll()) {
                        if (cmd != null && cmd.getName() != null) {
                            if (cmd.getName().toLowerCase().startsWith(partial)) {
                                suggestions.add(cmd.getName());
                            }
                            String[] aliases = cmd.getAliases();
                            if (aliases != null) {
                                for (String alias : aliases) {
                                    if (alias != null && alias.toLowerCase().startsWith(partial)) {
                                        suggestions.add(alias + " (" + cmd.getName() + ")");
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Suggest based on command context
                String cmdName = parts[0].toLowerCase();
                Command cmd = findCommand(cmdName);
                if (cmd != null) {
                    suggestForCommand(cmd, parts, afterPrefix.endsWith(" "));
                }
            }
            
            suggestions.sort(String::compareToIgnoreCase);
        } catch (Exception e) {
            Psyop.LOG.error("Error updating suggestions", e);
            suggestions.clear();
        }
    }
    
    private Command findCommand(String name) {
        if (name == null) return null;
        try {
            CommandRegistry registry = CommandManager.get().getRegistry();
            if (registry == null) return null;
            
            for (Command cmd : registry.getAll()) {
                if (cmd == null) continue;
                if (cmd.getName() != null && cmd.getName().equalsIgnoreCase(name)) return cmd;
                String[] aliases = cmd.getAliases();
                if (aliases != null) {
                    for (String alias : aliases) {
                        if (alias != null && alias.equalsIgnoreCase(name)) return cmd;
                    }
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error finding command", e);
        }
        return null;
    }
    
    private void suggestForCommand(Command cmd, String[] parts, boolean hasTrailingSpace) {
        if (cmd == null || parts == null || parts.length == 0) return;
        
        try {
            String cmdName = cmd.getName();
            if (cmdName == null) return;
            
            int argIndex = hasTrailingSpace ? parts.length : parts.length - 1;
            String partial = (hasTrailingSpace || parts.length <= 1) ? "" : parts[parts.length - 1].toLowerCase();
            
            // Module commands
            if (cmdName.equals("toggle") || cmdName.equals("enable") || cmdName.equals("disable") ||
                cmdName.equals("info") || cmdName.equals("bind") || cmdName.equals("unbind") ||
                cmdName.equals("settings") || cmdName.equals("set") || cmdName.equals("reset")) {
                if (argIndex == 1) {
                    suggestModules(partial);
                } else if (argIndex == 2 && cmdName.equals("toggle")) {
                    suggestFromList(partial, "on", "off");
                } else if (argIndex == 2 && cmdName.equals("set") && parts.length > 1) {
                    suggestSettings(parts[1], partial);
                }
            }
            // Friend/Enemy commands
            else if (cmdName.equals("friend") || cmdName.equals("enemy")) {
                if (argIndex == 1) {
                    suggestFromList(partial, "add", "remove", "list");
                } else if (argIndex == 2 && parts.length > 1 && parts[1].equalsIgnoreCase("add")) {
                    suggestOnlinePlayers(partial);
                }
            }
            // Config commands
            else if (cmdName.equals("config")) {
                if (argIndex == 1) {
                    suggestFromList(partial, "save", "load", "delete", "list");
                }
            }
            // Clip commands
            else if (cmdName.equals("clip")) {
                if (argIndex == 1) {
                    suggestFromList(partial, "up", "down", "north", "south", "east", "west");
                }
            }
            // Modules command
            else if (cmdName.equals("modules")) {
                if (argIndex == 1) {
                    suggestCategories(partial);
                }
            }
            // Macro commands
            else if (cmdName.equals("macro")) {
                if (argIndex == 1) {
                    suggestFromList(partial, "add", "remove", "run", "list");
                }
            }
            // Help command
            else if (cmdName.equals("help")) {
                if (argIndex == 1) {
                    CommandRegistry registry = CommandManager.get().getRegistry();
                    if (registry != null) {
                        for (Command c : registry.getAll()) {
                            if (c != null && c.getName() != null && c.getName().toLowerCase().startsWith(partial)) {
                                suggestions.add(c.getName());
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error suggesting for command", e);
        }
    }
    
    private void suggestModules(String partial) {
        if (partial == null) partial = "";
        try {
            if (Categories.INDEX == null || Psyop.MODULES == null) return;
            
            for (Category category : Categories.INDEX) {
                if (category == null) continue;
                List<Module> modules = Psyop.MODULES.getModules(category);
                if (modules == null) continue;
                
                for (Module module : modules) {
                    if (module == null) continue;
                    String label = module.getLabel();
                    if (label != null && label.toLowerCase().startsWith(partial)) {
                        suggestions.add(label);
                    }
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error suggesting modules", e);
        }
    }
    
    private void suggestSettings(String moduleName, String partial) {
        if (moduleName == null || partial == null) return;
        try {
            var result = CommandManager.get().getResolver().resolveModule(moduleName);
            if (result != null && result.isSuccess() && result.value() != null) {
                var module = result.value();
                var groups = module.getGroupedSettings();
                if (groups != null) {
                    for (var group : groups) {
                        if (group == null) continue;
                        var settings = group.getRaw();
                        if (settings == null) continue;
                        
                        for (var setting : settings) {
                            if (setting != null && setting.isVisible()) {
                                String label = setting.label();
                                if (label != null && label.toLowerCase().startsWith(partial)) {
                                    suggestions.add(label);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error suggesting settings", e);
        }
    }
    
    private void suggestCategories(String partial) {
        if (partial == null) partial = "";
        try {
            if (Categories.INDEX == null) return;
            for (Category category : Categories.INDEX) {
                if (category != null && category.name != null && category.name.toLowerCase().startsWith(partial)) {
                    suggestions.add(category.name);
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error suggesting categories", e);
        }
    }
    
    private void suggestOnlinePlayers(String partial) {
        if (partial == null) partial = "";
        try {
            if (mc.getConnection() != null) {
                var players = mc.getConnection().getOnlinePlayers();
                if (players != null) {
                    for (var player : players) {
                        if (player != null && player.getProfile() != null) {
                            String name = player.getProfile().getName();
                            if (name != null && name.toLowerCase().startsWith(partial)) {
                                suggestions.add(name);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error suggesting players", e);
        }
    }
    
    private void suggestFromList(String partial, String... options) {
        if (partial == null) partial = "";
        if (options == null) return;
        for (String opt : options) {
            if (opt != null && opt.toLowerCase().startsWith(partial)) {
                suggestions.add(opt);
            }
        }
    }
    
    public void render(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!isCommandMode || graphics == null) return;
        
        try {
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            
            // Draw purple outline around chat input when in command mode
            int inputY = screenHeight - 14;
            int inputX = 4;
            int inputWidth = screenWidth - 8;
            int inputHeight = 12;
            
            // Draw outline (2px thick)
            graphics.fill(inputX - 2, inputY - 2, inputX + inputWidth + 2, inputY - 1, HIGHLIGHT_COLOR);
            graphics.fill(inputX - 2, inputY + inputHeight + 1, inputX + inputWidth + 2, inputY + inputHeight + 2, HIGHLIGHT_COLOR);
            graphics.fill(inputX - 2, inputY - 1, inputX - 1, inputY + inputHeight + 1, HIGHLIGHT_COLOR);
            graphics.fill(inputX + inputWidth + 1, inputY - 1, inputX + inputWidth + 2, inputY + inputHeight + 1, HIGHLIGHT_COLOR);
            
            // Draw suggestions
            if (!suggestions.isEmpty()) {
                int visibleCount = Math.min(suggestions.size() - scrollOffset, MAX_VISIBLE);
                visibleCount = Math.max(0, visibleCount);
                
                if (visibleCount == 0) return;
                
                int suggestionWidth = 100;
                
                // Calculate max width
                for (int i = 0; i < visibleCount; i++) {
                    int idx = i + scrollOffset;
                    if (idx >= 0 && idx < suggestions.size()) {
                        String s = suggestions.get(idx);
                        if (s != null) {
                            int w = mc.font.width(s) + 4;
                            suggestionWidth = Math.max(suggestionWidth, w);
                        }
                    }
                }
                
                int suggestionX = inputX;
                int suggestionY = inputY - 4 - (visibleCount * SUGGESTION_HEIGHT);
                
                // Background
                graphics.fill(suggestionX, suggestionY, suggestionX + suggestionWidth, inputY - 2, SUGGESTION_BG);
                
                // Draw each suggestion
                for (int i = 0; i < visibleCount; i++) {
                    int idx = i + scrollOffset;
                    if (idx < 0 || idx >= suggestions.size()) continue;
                    
                    int y = suggestionY + (i * SUGGESTION_HEIGHT);
                    boolean selected = idx == selectedIndex;
                    
                    if (selected) {
                        graphics.fill(suggestionX, y, suggestionX + suggestionWidth, y + SUGGESTION_HEIGHT, SUGGESTION_SELECTED);
                    }
                    
                    String text = suggestions.get(idx);
                    if (text != null) {
                        int textColor = selected ? SUGGESTION_TEXT : SUGGESTION_TEXT_DIM;
                        graphics.drawString(mc.font, text, suggestionX + 2, y + 2, textColor, false);
                    }
                }
                
                // Scroll indicator
                if (suggestions.size() > MAX_VISIBLE) {
                    int totalHeight = visibleCount * SUGGESTION_HEIGHT;
                    int scrollBarHeight = Math.max(4, (int) ((float) MAX_VISIBLE / suggestions.size() * totalHeight));
                    int scrollBarY = suggestionY + (int) ((float) scrollOffset / Math.max(1, suggestions.size() - MAX_VISIBLE) * (totalHeight - scrollBarHeight));
                    graphics.fill(suggestionX + suggestionWidth - 2, scrollBarY, suggestionX + suggestionWidth, scrollBarY + scrollBarHeight, 0xFFFFFFFF);
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error rendering suggestions", e);
        }
    }

    
    public boolean keyPressed(int keyCode) {
        if (!isCommandMode || suggestions.isEmpty()) return false;
        
        try {
            // Tab = 258, Up = 265, Down = 264
            if (keyCode == 258) { // Tab - apply suggestion
                applySuggestion();
                return true;
            } else if (keyCode == 265) { // Up - cycle up (wrap to bottom)
                if (selectedIndex > 0) {
                    selectedIndex--;
                } else {
                    selectedIndex = suggestions.size() - 1; // Wrap to bottom
                }
                ensureVisible();
                return true;
            } else if (keyCode == 264) { // Down - cycle down (wrap to top)
                if (selectedIndex < suggestions.size() - 1) {
                    selectedIndex++;
                } else {
                    selectedIndex = 0; // Wrap to top
                }
                ensureVisible();
                return true;
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error handling key press", e);
        }
        return false;
    }
    
    private void ensureVisible() {
        if (suggestions.isEmpty()) return;
        
        // Clamp selectedIndex
        selectedIndex = Math.max(0, Math.min(selectedIndex, suggestions.size() - 1));
        
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        } else if (selectedIndex >= scrollOffset + MAX_VISIBLE) {
            scrollOffset = selectedIndex - MAX_VISIBLE + 1;
        }
        
        // Clamp scrollOffset
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, suggestions.size() - MAX_VISIBLE)));
    }
    
    private void applySuggestion() {
        if (suggestions.isEmpty() || selectedIndex < 0 || selectedIndex >= suggestions.size()) return;
        
        try {
            String suggestion = suggestions.get(selectedIndex);
            if (suggestion == null) return;
            
            // Remove alias indicator if present
            if (suggestion.contains(" (")) {
                suggestion = suggestion.substring(0, suggestion.indexOf(" ("));
            }
            
            String text = currentInput;
            if (text == null) text = CommandManager.PREFIX;
            
            String afterPrefix = text.length() > CommandManager.PREFIX.length() 
                ? text.substring(CommandManager.PREFIX.length()) 
                : "";
            String[] parts = afterPrefix.split("\\s+", -1);
            
            StringBuilder newText = new StringBuilder(CommandManager.PREFIX);
            
            if (parts.length <= 1 && !afterPrefix.endsWith(" ")) {
                // Replacing command name
                newText.append(suggestion).append(" ");
            } else {
                // Replacing argument
                for (int i = 0; i < parts.length - 1; i++) {
                    newText.append(parts[i]).append(" ");
                }
                newText.append(suggestion).append(" ");
            }
            
            if (input != null) {
                input.setValue(newText.toString());
                input.setCursorPosition(newText.length());
            }
            updateSuggestions(newText.toString());
        } catch (Exception e) {
            Psyop.LOG.error("Error applying suggestion", e);
        }
    }
    
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!isCommandMode || suggestions.isEmpty()) return false;
        
        try {
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            int inputY = screenHeight - 14;
            int suggestionX = 4;
            
            int visibleCount = Math.min(suggestions.size() - scrollOffset, MAX_VISIBLE);
            visibleCount = Math.max(0, visibleCount);
            if (visibleCount == 0) return false;
            
            int suggestionY = inputY - 4 - (visibleCount * SUGGESTION_HEIGHT);
            
            // Calculate width
            int suggestionWidth = 100;
            for (int i = 0; i < visibleCount; i++) {
                int idx = i + scrollOffset;
                if (idx >= 0 && idx < suggestions.size()) {
                    String s = suggestions.get(idx);
                    if (s != null) {
                        int w = mc.font.width(s) + 4;
                        suggestionWidth = Math.max(suggestionWidth, w);
                    }
                }
            }
            
            if (mouseX >= suggestionX && mouseX <= suggestionX + suggestionWidth &&
                mouseY >= suggestionY && mouseY <= inputY - 2) {
                int clickedIndex = (mouseY - suggestionY) / SUGGESTION_HEIGHT + scrollOffset;
                if (clickedIndex >= 0 && clickedIndex < suggestions.size()) {
                    selectedIndex = clickedIndex;
                    applySuggestion();
                    return true;
                }
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error handling mouse click", e);
        }
        return false;
    }
    
    public boolean mouseScrolled(double delta) {
        if (!isCommandMode || suggestions.isEmpty()) return false;
        
        try {
            int maxScroll = Math.max(0, suggestions.size() - MAX_VISIBLE);
            
            if (delta > 0) {
                scrollOffset = Math.max(0, scrollOffset - 1);
            } else {
                scrollOffset = Math.min(maxScroll, scrollOffset + 1);
            }
        } catch (Exception e) {
            Psyop.LOG.error("Error handling mouse scroll", e);
        }
        return true;
    }
}
