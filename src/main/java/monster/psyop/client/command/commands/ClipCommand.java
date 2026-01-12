package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Command to teleport in a direction.
 * Usage: @clip <direction> <blocks>
 */
public class ClipCommand extends Command {
    
    public ClipCommand() {
        super("clip", "Teleport in a direction");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 2);
        
        Minecraft mc = Psyop.MC;
        if (mc.player == null) {
            ChatFeedback.error("Not in game");
            return;
        }
        
        String direction = args[0].toLowerCase();
        double blocks = parseFloat(args[1]);
        
        Vec3 pos = mc.player.position();
        Vec3 newPos;
        
        switch (direction) {
            case "up" -> newPos = pos.add(0, blocks, 0);
            case "down" -> newPos = pos.add(0, -blocks, 0);
            case "north" -> newPos = pos.add(0, 0, -blocks);
            case "south" -> newPos = pos.add(0, 0, blocks);
            case "east" -> newPos = pos.add(blocks, 0, 0);
            case "west" -> newPos = pos.add(-blocks, 0, 0);
            default -> throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Invalid direction: " + direction + " (use up, down, north, south, east, west)");
        }
        
        mc.player.setPos(newPos.x, newPos.y, newPos.z);
        ChatFeedback.success("Clipped %.1f blocks %s", blocks, direction);
    }
    
    @Override
    public String getUsage() {
        return "@clip <up|down|north|south|east|west> <blocks>";
    }
}
