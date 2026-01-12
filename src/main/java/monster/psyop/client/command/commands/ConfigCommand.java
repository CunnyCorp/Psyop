package monster.psyop.client.command.commands;

import monster.psyop.client.Psyop;
import monster.psyop.client.command.Command;
import monster.psyop.client.command.exception.CommandErrorType;
import monster.psyop.client.command.exception.CommandException;
import monster.psyop.client.command.util.ChatFeedback;
import monster.psyop.client.utility.PathIndex;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Command to manage configurations.
 * Usage: @config save|load|delete|list [name]
 * Alias: @cfg
 */
public class ConfigCommand extends Command {
    
    private static final Path CONFIGS_DIR = PathIndex.CLIENT.resolve("configs");
    
    public ConfigCommand() {
        super("config", "Manage configurations", "cfg");
    }
    
    @Override
    public void execute(String[] args) throws CommandException {
        requireArgs(args, 1);
        
        String subcommand = args[0].toLowerCase();
        
        switch (subcommand) {
            case "save" -> {
                requireArgs(args, 2);
                String name = args[1];
                Path configPath = CONFIGS_DIR.resolve(name + ".json");
                try {
                    Files.createDirectories(CONFIGS_DIR);
                } catch (IOException e) {
                    throw new CommandException(CommandErrorType.EXECUTION_ERROR,
                        "Failed to create configs directory: " + e.getMessage());
                }
                Psyop.CONFIG.save(configPath);
                ChatFeedback.success("Saved configuration '%s'", name);
            }
            case "load" -> {
                requireArgs(args, 2);
                String name = args[1];
                Path configPath = CONFIGS_DIR.resolve(name + ".json");
                if (!Files.exists(configPath)) {
                    throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                        "Configuration not found: " + name);
                }
                Psyop.CONFIG.load(configPath);
                ChatFeedback.success("Loaded configuration '%s'", name);
            }
            case "delete", "del" -> {
                requireArgs(args, 2);
                String name = args[1];
                Path configPath = CONFIGS_DIR.resolve(name + ".json");
                if (!Files.exists(configPath)) {
                    throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                        "Configuration not found: " + name);
                }
                try {
                    Files.delete(configPath);
                    ChatFeedback.success("Deleted configuration '%s'", name);
                } catch (IOException e) {
                    throw new CommandException(CommandErrorType.EXECUTION_ERROR,
                        "Failed to delete configuration: " + e.getMessage());
                }
            }
            case "list" -> {
                ChatFeedback.info("Saved configurations:");
                try {
                    if (!Files.exists(CONFIGS_DIR)) {
                        ChatFeedback.info("  (none)");
                        return;
                    }
                    try (Stream<Path> files = Files.list(CONFIGS_DIR)) {
                        boolean found = false;
                        for (Path path : files.toList()) {
                            String fileName = path.getFileName().toString();
                            if (fileName.endsWith(".json")) {
                                ChatFeedback.info("  %s", fileName.replace(".json", ""));
                                found = true;
                            }
                        }
                        if (!found) {
                            ChatFeedback.info("  (none)");
                        }
                    }
                } catch (IOException e) {
                    throw new CommandException(CommandErrorType.EXECUTION_ERROR,
                        "Failed to list configurations: " + e.getMessage());
                }
            }
            default -> throw new CommandException(CommandErrorType.INVALID_ARGUMENT,
                "Unknown subcommand: " + subcommand + " (use save, load, delete, or list)");
        }
    }
    
    @Override
    public String getUsage() {
        return "@config save|load|delete|list [name]";
    }
}
