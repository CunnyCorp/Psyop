package monster.psyop.client.command.commands;

import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.config.sub.PlayerRole;
import monster.psyop.client.framework.friends.FriendManager;

import java.util.Map;

/**
 * Command to manage the enemy list.
 * Usage: @enemy add|remove|list [player]
 * Alias: @en
 */
public class EnemyCommand extends Command {
    
    public EnemyCommand() {
        super("enemy", "Manage the enemy list", "en");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "add" -> {
                requireArgs(args, 2);
                String player = args[1];
                FriendManager.addRole(player, "Enemy");
                ChatFeedback.success("Added %s to enemies", player);
            }
            case "remove", "rem", "del" -> {
                requireArgs(args, 2);
                String player = args[1];
                FriendManager.removeFriend(player);
                ChatFeedback.success("Removed %s from enemies", player);
            }
            case "list" -> {
                int count = 0;
                ChatFeedback.info("Enemies:");
                for (Map.Entry<String, PlayerRole> entry : FriendManager.roles.entrySet()) {
                    if (entry.getValue().roleType != null && entry.getValue().roleType.name.equals("Enemy")) {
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
        return "@enemy add|remove|list [player]";
    }
}
