package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Command to display current coordinates.
 * Usage: @coords
 */
public class CoordsCommand extends Command {
    
    public CoordsCommand() {
        super("coords", "Display current coordinates", "pos");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        Minecraft mc = Psyop.MC;
        if (mc.player == null) {
            ChatFeedback.error("Not in game");
            return;
        }
        
        Vec3 pos = mc.player.position();
        String dimension = mc.player.level().dimension().location().toString();
        
        ChatFeedback.info("Position: %.1f, %.1f, %.1f", pos.x, pos.y, pos.z);
        ChatFeedback.info("Dimension: %s", dimension);
    }
    
    @Override
    public String getUsage() {
        return "@coords";
    }
}
