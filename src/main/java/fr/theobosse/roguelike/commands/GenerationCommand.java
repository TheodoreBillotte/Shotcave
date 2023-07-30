package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.generation.Level;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3i;

public class GenerationCommand implements CommandExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cCommand must be run by aa player!");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("§cFormat: /generation <dungeon>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cThe entered dungeon was not found!");
            return true;
        }

        player.sendMessage("§aGenerating dungeon...");
        level.getGenerator().generate(player.getLocation(), 50, new Vector3i(25, player.getLocation().getBlockY(), 25));
        player.sendMessage("§aFinished generating dungeon!");
        return true;
    }
}
