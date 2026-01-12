package monster.psyop.client.command.commands;

import imgui.type.ImString;
import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.config.sub.PlayerRole;
import monster.psyop.client.framework.friends.FriendManager;
import monster.psyop.client.impl.modules.misc.Friends;

import java.util.Map;

/**
 * Command to manage the friend list.
 * Usage: @friend add|remove|list [player]
 * Alias: @fr
 */
public class FriendCommand extends Command {
    
    public FriendCommand() {
        super("friend", "Manage the friend list", "fr");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "add" -> {
                requireArgs(args, 2);
                String player = args[1];
                FriendManager.addRole(player, "Friend");
                // Also add to Friends module player list
                Friends module = Psyop.MODULES.get(Friends.class);
                if (module != null) {
                    // Check if not already in list
                    boolean exists = module.players.value().stream()
                        .anyMatch(s -> s.get().equalsIgnoreCase(player));
                    if (!exists) {
                        module.players.value().add(new ImString(player));
                    }
                }
                ChatFeedback.success("Added %s to friends", player);
            }
            case "remove", "rem", "del" -> {
                requireArgs(args, 2);
                String player = args[1];
                FriendManager.removeFriend(player);
                // Also remove from Friends module player list
                Friends module = Psyop.MODULES.get(Friends.class);
                if (module != null) {
                    module.players.value().removeIf(s -> s.get().equalsIgnoreCase(player));
                }
                ChatFeedback.success("Removed %s from friends", player);
            }
            case "list" -> {
                int count = 0;
                ChatFeedback.info("Friends:");
                for (Map.Entry<String, PlayerRole> entry : FriendManager.roles.entrySet()) {
                    if (entry.getValue().roleType != null && entry.getValue().roleType.name.equals("Friend")) {
                        ChatFeedback.info("  %s", entry.getKey());
                        count++;
                    }
                }
                if (count == 0) {
                    ChatFeedback.info("  (none)");
                }
            }
            default -> throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Unknown subcommand: " + subcommand + " (use add, remove, or list)");
        }
    }
    
    @Override
    public String getUsage() {
        return "@friend add|remove|list [player]";
    }
}
