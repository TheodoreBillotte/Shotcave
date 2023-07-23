package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.LootCrate;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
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

public class LootCrateCommand implements CommandExecutor, @Nullable TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player) sender;

        if (args.length == 1) {
            if (Configs.getConfig("lootCrates") == null) {
                DebugUtil.warnSenderAndLogger(sender, "§clootCrates.yml doesn't exist, or cannot be accessed.");
                return false;
            }

            String id = args[0];
            LootCrate lootCrate = LootCrate.getLootCrate(id);
            if (lootCrate == null) {
                DebugUtil.warnSenderAndLogger(sender, "§cLoot crate '"+ id +"' not found.");
                return false;
            }
            lootCrate.create(player.getLocation());
        } else {
            player.sendMessage("§cInvalid number of arguments. Type /help lootcrate for usage.");
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("lootCrates");
            ArrayList<String> loots = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], loots, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
