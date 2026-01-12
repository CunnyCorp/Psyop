package monster.psyop.client.command;

import imgui.type.ImBoolean;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import monster.psyop.client.Psyop;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.AbbreviationResolver;
import monster.psyop.client.command.util.ResolveResult;
import monster.psyop.client.framework.modules.Module;
import monster.psyop.client.framework.modules.settings.Setting;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Abstract base class for all chat commands.
 */
public abstract class Command {
    protected final String name;
    protected final String description;
    protected final String[] aliases;
    
    protected static final AbbreviationResolver resolver = new AbbreviationResolver();
    
    public Command(String name, String description, String... aliases) {
        this.name = name;
        this.description = description;
        this.aliases = aliases != null ? aliases : new String[0];
    }
    
    /**
     * Executes the command with the given arguments.
     * @param args The command arguments (excluding the command name)
     * @throws CommandException if execution fails
     */
    public abstract void execute(String[] args) throws CommandException;
    
    /**
     * Returns the usage string for this command.
     */
    public abstract String getUsage();
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String[] getAliases() {
        return aliases;
    }
    
    // ==================== Argument Parsing Utilities ====================
    
    /**
     * Parses a module name with abbreviation support.
     */
    protected Module parseModule(String input) throws CommandException {
        ResolveResult<Module> result = resolver.resolveModule(input);
        
        if (result.isNotFound()) {
            throw new CommandException(CommandErrorType.MODULE_NOT_FOUND, 
                "Module not found: " + input);
        }
        
        if (result.isAmbiguous()) {
            List<String> names = result.matches().stream()
                .map(Module::getLabel)
                .collect(Collectors.toList());
            throw new CommandException(CommandErrorType.AMBIGUOUS_MATCH,
                "Ambiguous module: " + input + " (" + String.join(", ", names) + ")",
                names);
        }
        
        return result.value();
    }
    
    /**
     * Parses a setting name within a module with abbreviation support.
     */
    protected Setting<?, ?> parseSetting(Module module, String input) throws CommandException {
        ResolveResult<Setting<?, ?>> result = resolver.resolveSetting(module, input);
        
        if (result.isNotFound()) {
            throw new CommandException(CommandErrorType.SETTING_NOT_FOUND,
                "Setting not found: " + input);
        }
        
        if (result.isAmbiguous()) {
            List<String> names = result.matches().stream()
                .map(s -> s.name)
                .collect(Collectors.toList());
            throw new CommandException(CommandErrorType.AMBIGUOUS_MATCH,
                "Ambiguous setting: " + input + " (" + String.join(", ", names) + ")",
                names);
        }
        
        return result.value();
    }
    
    /**
     * Parses an integer argument.
     */
    protected int parseInt(String input) throws CommandException {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Invalid integer: " + input);
        }
    }
    
    /**
     * Parses a float argument.
     */
    protected float parseFloat(String input) throws CommandException {
        try {
            return Float.parseFloat(input);
        } catch (NumberFormatException e) {
            throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Invalid number: " + input);
        }
    }
    
    /**
     * Parses a boolean argument (on/off, true/false, 1/0).
     */
    protected boolean parseBoolean(String input) throws CommandException {
        String lower = input.toLowerCase();
        if (lower.equals("on") || lower.equals("true") || lower.equals("1") || lower.equals("yes")) {
            return true;
        }
        if (lower.equals("off") || lower.equals("false") || lower.equals("0") || lower.equals("no")) {
            return false;
        }
        throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
            "Invalid boolean: " + input + " (use on/off, true/false, or 1/0)");
    }
    
    /**
     * Parses an enum argument.
     */
    protected <E extends Enum<E>> E parseEnum(String input, Class<E> enumClass) throws CommandException {
        String lowerInput = input.toLowerCase();
        for (E constant : enumClass.getEnumConstants()) {
            if (constant.name().toLowerCase().equals(lowerInput) ||
                constant.name().toLowerCase().startsWith(lowerInput)) {
                return constant;
            }
        }
        
        String validValues = java.util.Arrays.stream(enumClass.getEnumConstants())
            .map(Enum::name)
            .collect(Collectors.joining(", "));
        throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
            "Invalid value: " + input + " (valid: " + validValues + ")");
    }
    
    /**
     * Requires a minimum number of arguments.
     */
    protected void requireArgs(String[] args, int min) throws CommandException {
        if (args.length < min) {
            throw new CommandException(CommandErrorType.MISSING_ARGUMENT,
                "Missing argument. Usage: " + getUsage());
        }
    }
    
    /**
     * Sets a setting value based on its type.
     */
    protected void setSettingValue(Setting<?, ?> setting, String valueStr) throws CommandException {
        Object currentValue = setting.value();
        
        try {
            if (currentValue instanceof ImBoolean) {
                boolean val = parseBoolean(valueStr);
                setting.setGenericValue(new ImBoolean(val));
            } else if (currentValue instanceof ImInt) {
                int val = parseInt(valueStr);
                setting.setGenericValue(new ImInt(val));
            } else if (currentValue instanceof ImFloat) {
                float val = parseFloat(valueStr);
                setting.setGenericValue(new ImFloat(val));
            } else if (currentValue instanceof Boolean) {
                setting.setGenericValue(parseBoolean(valueStr));
            } else if (currentValue instanceof Integer) {
                setting.setGenericValue(parseInt(valueStr));
            } else if (currentValue instanceof Float) {
                setting.setGenericValue(parseFloat(valueStr));
            } else if (currentValue instanceof Double) {
                setting.setGenericValue((double) parseFloat(valueStr));
            } else if (currentValue instanceof String) {
                setting.setGenericValue(valueStr);
            } else {
                throw new CommandException(CommandErrorType.INVALID_VALUE,
                    "Cannot set value for setting type: " + currentValue.getClass().getSimpleName());
            }
        } catch (CommandException e) {
            throw e;
        } catch (Exception e) {
            throw new CommandException(CommandErrorType.INVALID_VALUE,
                "Invalid value for setting: " + setting.name);
        }
    }
}
