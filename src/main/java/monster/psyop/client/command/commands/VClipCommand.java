package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Command to teleport vertically.
 * Usage: @vclip <blocks>
 */
public class VClipCommand extends Command {
    
    public VClipCommand() {
        super("vclip", "Teleport vertically");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        Minecraft mc = Psyop.MC;
        if (mc.player == null) {
            ChatFeedback.error("Not in game");
            return;
        }
        
        double blocks = parseFloat(args[0]);
        Vec3 pos = mc.player.position();
        
        mc.player.setPos(pos.x, pos.y + blocks, pos.z);
        ChatFeedback.success("Clipped %.1f blocks vertically", blocks);
    }
    
    @Override
    public String getUsage() {
        return "@vclip <blocks>";
    }
}
