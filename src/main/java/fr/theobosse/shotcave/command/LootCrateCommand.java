package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.lootcrate.LootCrate;
import fr.theobosse.shotcave.object.lootcrate.LootCrateManager;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LootCrateCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return false;

        if (args.length == 1) {
            if (Configs.getConfig("lootcrates") == null) {
                LoggerUtil.warnSenderAndLogger(sender, "§clootcrates.yml doesn't exist, or cannot be accessed.");
                return false;
            }

            String id = args[0];
            LootCrate lootCrate = LootCrateManager.getLootCrate(id);
            if (lootCrate == null) {
                LoggerUtil.warnSenderAndLogger(sender, "§cLoot crate '" + id + "' not found.");
                return false;
            }
            IGame game = ShotcaveGameManager.getGameStatic(player);
            if (game == null) {
                player.sendMessage(Text.get("command.game.not-in-game"));
                return false;
            }
            lootCrate.create(game, player.getLocation());
        } else {
            player.sendMessage("§cInvalid number of arguments. Type /help lootcrate for usage.");
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("lootcrates");
            if (config == null) return null;
            ArrayList<String> loots = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], loots, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
