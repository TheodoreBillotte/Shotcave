package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.LootCrateManager;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.Nameable;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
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
        if (args.length != 2) {
            player.sendMessage("§cInvalid number of arguments. Type /help lootcrate for usage.");
            return false;
        }

        YamlConfiguration config = Configs.getConfig("lootcrates");
        if (config == null) {
            LoggerUtil.warnSenderAndLogger(sender, "§clootcrates.yml doesn't exist, or cannot be accessed.");
            return false;
        }

        String crateId = args[1];
        ILootCrateConfig lootCrateConfig = LootCrateManager.getInstance().getLootCrateConfig(crateId);
        if (lootCrateConfig == null) {
            player.sendMessage("§cLoot crate '" + crateId + "' not found.");
            return false;
        }

        String subcommand = args[0];
        if (subcommand.equals("block")) {
            IGame game = GameManager.getInstance().getGame(player);
            if (game == null) {
                player.sendMessage(Text.get("command.game.not-in-game"));
                return false;
            }
            lootCrateConfig.create(game, player.getLocation(), game.getLevel());

        } else if (subcommand.equals("roomblock")) {
            Block block = player.getWorld().getBlockAt(player.getLocation());
            block.setType(lootCrateConfig.getBlockMaterial());
            if (!(block.getState() instanceof TileState)) {
                block.setType(Material.BARREL);
            }
            if (!(block.getState() instanceof TileState tileState)) {
                player.sendMessage("§cBlock could not be set to tile entity");
                return false;
            }

            DataContainer dataContainer = new DataContainer(tileState);
            dataContainer.setString("type", "loot-crate-room-block");
            dataContainer.setString("loot-crate-id", crateId);

            if (tileState instanceof Nameable nameable) {
                nameable.setCustomName("§eLoot crate: §r'" + crateId + "'");
            }

        } else {
            player.sendMessage("§cInvalid command: " + args[0]);
        }


        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return GameUtil.getCommandCompletions(args[0], "block", "roomblock");
        } else if (args.length == 2) {
            YamlConfiguration config = Configs.getConfig("lootcrates");
            if (config == null) return null;
            ArrayList<String> loots = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[1], loots, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
