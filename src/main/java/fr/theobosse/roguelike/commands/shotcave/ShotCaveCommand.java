package fr.theobosse.roguelike.commands.shotcave;

import fr.theobosse.roguelike.translation.Text;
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

    private final HashMap<String, CommandBuilder> commands = new HashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("""
                §6§l       ★★★★★★★★★★ Shotcave ★★★★★★★★★★\\n
                §6§lA Minecraft plugin by Theobosse, Yolwoocle and Gouspourd\\n
                §6§lUse /game help for a list of commands.
                """);
            return false;
        }

        if (args[0].equals("help")) {
            sender.sendMessage("§6§l       ★★★★★★★★★★ HELP ★★★★★★★★★★\\n");
            for (CommandBuilder commandBuilder: commands.values()) {
                sender.sendMessage("§6§l" + commandBuilder.getName() + "§r:");
                if (commandBuilder.getDescription() != null)
                    sender.sendMessage("§6§lDescription: §r" + commandBuilder.getDescription());
                if (commandBuilder.getUsage() != null)
                    sender.sendMessage("§6§lUsage: §r" + commandBuilder.getUsage());
                sender.sendMessage("\n");
            }
            return true;
        }

        CommandBuilder commandBuilder = commands.get(args[0]);
        if (commandBuilder == null) {
            sender.sendMessage(Text.format("command.generic.invalid-command", args[0]));
            return false;
        }

        if (commandBuilder.getPermission() != null && !sender.hasPermission(commandBuilder.getPermission())) {
            sender.sendMessage(Text.format("command.generic.no-permission", commandBuilder.getPermission()));
            return false;
        }

        if (commandBuilder.getCommandExecutor() == null) {
            sender.sendMessage(Text.format("command.generic.no-command-executor", commandBuilder.getName()));
            return false;
        }

        commandBuilder.getCommandExecutor().onCommand(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1)
            StringUtil.copyPartialMatches(args[0], commands.keySet(), completions);
        else if (args.length > 1) {
            CommandBuilder commandBuilder = commands.get(args[0]);
            if (commandBuilder != null && commandBuilder.getTabCompleter() != null)
                return commandBuilder.getTabCompleter().onTabComplete(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
        }
        return completions;
    }

    public void registerCommand(CommandBuilder commandBuilder) {
        commands.put(commandBuilder.getName(), commandBuilder);
    }
}
