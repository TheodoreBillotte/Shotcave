package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GenerationCommand implements CommandExecutor, TabCompleter {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cCommand must be run by a player!");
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

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        ArrayList<String> completions = new ArrayList<>();
        YamlConfiguration config = Configs.getConfig("levels");
        if (config == null) return null;

        if (args.length == 0) {
            completions = new ArrayList<>(config.getKeys(false));
            Collections.sort(completions);
            return completions;
        }

        if (args.length == 1) {
            StringUtil.copyPartialMatches(args[0], config.getKeys(false), completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}