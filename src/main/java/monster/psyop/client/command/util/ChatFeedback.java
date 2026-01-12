package monster.psyop.client.command.util;

import monster.psyop.client.Psyop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

/**
 * Utility class for displaying formatted chat feedback to the user.
 * All messages are prefixed with {PSYOP}.
 */
public class ChatFeedback {
    public static final String PREFIX = "{PSYOP}";
    
    private static final Minecraft MC = Minecraft.getInstance();
    
    /**
     * Displays an info message in chat.
     */
    public static void info(String message, Object... args) {
        sendMessage(ChatFormatting.GRAY, format(message, args));
    }
    
    /**
     * Displays a success message in chat.
     */
    public static void success(String message, Object... args) {
        sendMessage(ChatFormatting.GREEN, format(message, args));
    }
    
    /**
     * Displays an error message in chat.
     */
    public static void error(String message, Object... args) {
        sendMessage(ChatFormatting.RED, format(message, args));
    }
    
    /**
     * Displays a warning message in chat.
     */
    public static void warn(String message, Object... args) {
        sendMessage(ChatFormatting.YELLOW, format(message, args));
    }
    
    /**
     * Displays an ambiguity error with all matching candidates.
     */
    public static void ambiguity(String type, String input, List<String> matches) {
        String matchList = String.join(", ", matches);
        error("Ambiguous %s: %s (%s)", type, input, matchList);
    }
    
    /**
     * Formats a message with arguments using String.format.
     */
    public static String format(String message, Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        
        try {
            return String.format(message, args);
        } catch (Exception e) {
            // Fallback to simple replacement if format fails
            String result = message;
            for (Object arg : args) {
                result = result.replaceFirst("%[\\d.]*[sdfbcoxe]", arg != null ? arg.toString() : "null");
            }
            return result;
        }
    }
    
    /**
     * Sends a formatted message to chat with the PSYOP prefix.
     */
    private static void sendMessage(ChatFormatting color, String message) {
        if (MC.player == null) {
            Psyop.LOG.info("{} {}", PREFIX, message);
            return;
        }
        
        MutableComponent component = Component.empty();
        component.append(Component.literal(PREFIX + " ").withStyle(ChatFormatting.LIGHT_PURPLE));
        component.append(Component.literal(message).withStyle(color));
        
        MC.player.displayClientMessage(component, false);
    }
    
    /**
     * Builds a formatted message string with the prefix (for testing).
     */
    public static String buildMessage(String message) {
        return PREFIX + " " + message;
    }
}
