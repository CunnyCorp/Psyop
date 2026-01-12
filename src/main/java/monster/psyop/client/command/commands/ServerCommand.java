package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Command to display server information.
 * Usage: @server
 */
public class ServerCommand extends Command {
    
    public ServerCommand() {
        super("server", "Display server information");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        Minecraft mc = Psyop.MC;
        
        if (mc.getCurrentServer() == null) {
            ChatFeedback.info("Not connected to a server (singleplayer or not in game)");
            return;
        }
        
        ServerData server = mc.getCurrentServer();
        ChatFeedback.info("Server: %s", server.ip);
        
        if (mc.player != null && mc.getConnection() != null) {
            int ping = mc.getConnection().getPlayerInfo(mc.player.getUUID()) != null
                ? mc.getConnection().getPlayerInfo(mc.player.getUUID()).getLatency()
                : -1;
            if (ping >= 0) {
                ChatFeedback.info("Ping: %dms", ping);
            }
        }
    }
    
    @Override
    public String getUsage() {
        return "@server";
    }
}
