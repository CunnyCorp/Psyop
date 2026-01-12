package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;

/**
 * Command to send a raw chat message.
 * Usage: @say <message...>
 */
public class SayCommand extends Command {
    
    public SayCommand() {
        super("say", "Send a raw chat message");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        // Join all args into message
        String message = String.join(" ", args);
        
        Minecraft mc = Psyop.MC;
        if (mc.player != null && mc.getConnection() != null) {
            mc.player.connection.sendChat(message);
        } else {
            ChatFeedback.error("Cannot send message - not connected to server");
        }
    }
    
    @Override
    public String getUsage() {
        return "@say <message...>";
    }
}
