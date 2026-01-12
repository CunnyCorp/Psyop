package monster.psyop.client.command.commands;

import imgui.type.ImInt;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.framework.modules.Module;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Command to bind a key to a module.
 * Usage: @bind <module> <key>
 */
public class BindCommand extends Command {
    
    private static final Map<String, Integer> KEY_MAP = new HashMap<>();
    
    static {
        // Letters
        for (char c = 'A'; c <= 'Z'; c++) {
            KEY_MAP.put(String.valueOf(c), GLFW.GLFW_KEY_A + (c - 'A'));
        }
        // Numbers
        for (int i = 0; i <= 9; i++) {
            KEY_MAP.put(String.valueOf(i), GLFW.GLFW_KEY_0 + i);
        }
        // Function keys
        for (int i = 1; i <= 12; i++) {
            KEY_MAP.put("F" + i, GLFW.GLFW_KEY_F1 + (i - 1));
        }
        // Special keys
        KEY_MAP.put("SPACE", GLFW.GLFW_KEY_SPACE);
        KEY_MAP.put("TAB", GLFW.GLFW_KEY_TAB);
        KEY_MAP.put("ENTER", GLFW.GLFW_KEY_ENTER);
        KEY_MAP.put("ESCAPE", GLFW.GLFW_KEY_ESCAPE);
        KEY_MAP.put("BACKSPACE", GLFW.GLFW_KEY_BACKSPACE);
        KEY_MAP.put("DELETE", GLFW.GLFW_KEY_DELETE);
        KEY_MAP.put("INSERT", GLFW.GLFW_KEY_INSERT);
        KEY_MAP.put("HOME", GLFW.GLFW_KEY_HOME);
        KEY_MAP.put("END", GLFW.GLFW_KEY_END);
        KEY_MAP.put("PAGEUP", GLFW.GLFW_KEY_PAGE_UP);
        KEY_MAP.put("PAGEDOWN", GLFW.GLFW_KEY_PAGE_DOWN);
        KEY_MAP.put("UP", GLFW.GLFW_KEY_UP);
        KEY_MAP.put("DOWN", GLFW.GLFW_KEY_DOWN);
        KEY_MAP.put("LEFT", GLFW.GLFW_KEY_LEFT);
        KEY_MAP.put("RIGHT", GLFW.GLFW_KEY_RIGHT);
        KEY_MAP.put("LSHIFT", GLFW.GLFW_KEY_LEFT_SHIFT);
        KEY_MAP.put("RSHIFT", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KEY_MAP.put("LCTRL", GLFW.GLFW_KEY_LEFT_CONTROL);
        KEY_MAP.put("RCTRL", GLFW.GLFW_KEY_RIGHT_CONTROL);
        KEY_MAP.put("LALT", GLFW.GLFW_KEY_LEFT_ALT);
        KEY_MAP.put("RALT", GLFW.GLFW_KEY_RIGHT_ALT);
        KEY_MAP.put("NONE", -1);
    }
    
    public BindCommand() {
        super("bind", "Bind a key to a module");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 2);
        
        Module module = parseModule(args[0]);
        int keyCode = parseKey(args[1]);
        
        module.keybinding.value(new ImInt(keyCode));
        
        if (keyCode == -1) {
            ChatFeedback.success("Unbound %s", module.getLabel());
        } else {
            ChatFeedback.success("Bound %s to %s", module.getLabel(), args[1].toUpperCase());
        }
    }
    
    private int parseKey(String input) throws CommandException {
        String upper = input.toUpperCase();
        Integer keyCode = KEY_MAP.get(upper);
        
        if (keyCode != null) {
            return keyCode;
        }
        
        throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
            "Unknown key: " + input + " (use A-Z, 0-9, F1-F12, or special keys like SPACE, TAB, etc.)");
    }
    
    @Override
    public String getUsage() {
        return "@bind <module> <key>";
    }
}
