package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Command to teleport horizontally in facing direction.
 * Usage: @hclip <blocks>
 */
public class HClipCommand extends Command {
    
    public HClipCommand() {
        super("hclip", "Teleport horizontally in facing direction");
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
        
        // Get facing direction
        float yaw = mc.player.getYRot();
        double radians = Math.toRadians(yaw);
        
        double dx = -Math.sin(radians) * blocks;
        double dz = Math.cos(radians) * blocks;
        
        mc.player.setPos(pos.x + dx, pos.y, pos.z + dz);
        ChatFeedback.success("Clipped %.1f blocks forward", blocks);
    }
    
    @Override
    public String getUsage() {
        return "@hclip <blocks>";
    }
}
