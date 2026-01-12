package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;

/**
 * Command to clear chat history.
 * Usage: @clear
 */
public class ClearCommand extends Command {
    
    public ClearCommand() {
        super("clear", "Clear chat history");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        Minecraft mc = Psyop.MC;
        if (mc.gui != null && mc.gui.getChat() != null) {
            mc.gui.getChat().clearMessages(false);
            ChatFeedback.success("Chat cleared");
        }
    }
    
    @Override
    public String getUsage() {
        return "@clear";
    }
}
