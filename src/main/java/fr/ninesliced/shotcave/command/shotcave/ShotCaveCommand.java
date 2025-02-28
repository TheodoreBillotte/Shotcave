package fr.ninesliced.shotcave.command.shotcave;

import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ShotCaveCommand implements CommandExecutor, TabCompleter {

    private static final HashMap<String, CommandBuilder> commands = new HashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("""
                §e★★★★★★★★★★ §6§lShotcave §e★★★★★★★★★★
                
                §bA Minecraft plugin by §a§lTheobosse§b, §a§lYolwoocle §band §a§lGouspourd§b
                
                §bVersion: §a§l1.0.0
                
                §eUse §c/shotcave help §efor a list of commands.
                §eUse §c/shotcave credits §efor full credits.
                
                §e★★★★★★★★★★ §6§lShotcave §e★★★★★★★★★★
                """);
            return true;
        }

        CommandBuilder commandBuilder = commands.get(args[0]);
        if (commandBuilder == null) {
            sender.sendMessage(Text.format("command.generic.invalid-command", args[0]));
            return true;
        }

        if (commandBuilder.getPermission() != null && !sender.hasPermission(commandBuilder.getPermission())) {
            sender.sendMessage(Text.format("command.generic.no-permission", commandBuilder.getPermission()));
            return true;
        }

        if (commandBuilder.getCommandExecutor() == null) {
            sender.sendMessage(Text.format("command.generic.no-command-executor", commandBuilder.getName()));
            return true;
        }

        commandBuilder.getCommandExecutor().onCommand(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> allowedCommands = new ArrayList<>();
            for (CommandBuilder commandBuilder: commands.values()) {
                if (commandBuilder.getPermission() == null || sender.hasPermission(commandBuilder.getPermission()))
                    allowedCommands.add(commandBuilder.getName());
            }

            StringUtil.copyPartialMatches(args[0], allowedCommands, completions);
        } else if (args.length > 1) {
            CommandBuilder commandBuilder = commands.get(args[0]);
            if (commandBuilder != null && commandBuilder.getTabCompleter() != null && commandBuilder.getPermission() != null && sender.hasPermission(commandBuilder.getPermission()))
                return commandBuilder.getTabCompleter().onTabComplete(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
        }
        return completions;
    }

    public static void registerCommand(CommandBuilder commandBuilder) {
        commands.put(commandBuilder.getName(), commandBuilder);
    }

    public static List<CommandBuilder> getCommands() {
        return new ArrayList<>(commands.values());
    }
}
