package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MobCommand implements CommandExecutor, @Nullable TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can run this command.");
            return false;
        }

        int nbMobSpawned = 1;
        if (args.length == 2) {
            try {
                nbMobSpawned = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cInvalid second argument: '" + args[1] + "' is not a number.");
            }
        }

        if (1 <= args.length && args.length <= 2) {
            String id = args[0];
            ConfigurationSection section = Configs.getConfig("mobs").getConfigurationSection(id);
            if (section == null) {
                player.sendMessage("§cMob '" + id + " doesn't exist.");
                return false;
            }
            Enemy enemy = new Enemy(section);

            for (int i = 1; i <= nbMobSpawned; i++){
                enemy.spawn(player.getLocation());
            }
            return true;
        } else {
            player.sendMessage("§cInvalid number of arguments. Usage: /mob [enemy] [number]");
            return false;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("mobs");
            ArrayList<String> mobs = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], mobs, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
