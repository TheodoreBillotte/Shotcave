package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.object.ShopDisplay;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ShopDisplayCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length >= 2) {
            switch (args[0]) {
                case "spawn" -> spawnDisplay(player, args);
                case "block" -> blockDisplay(player, args);
            }
        } else {
            player.sendMessage(Text.format("command.generic.invalid-number-args-help", "shopdisplay"));
        }

        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return GameUtil.getCommandCompletions(args[0], "spawn", "block");
        } else if (args.length == 2) {
            YamlConfiguration config = Configs.getConfig("loottables");
            if (config == null) return null;
            return GameUtil.getCommandCompletions(args[1], config.getKeys(false));
        }
        return null;
    }

    private void spawnDisplay(Player player, String[] args) {
        LootTableContainer lootTable = new LootTableContainer(args[1]);
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game!");
            return;
        }
        ShopDisplay.spawn(
                game,
                player.getLocation(),
                lootTable,
                args.length >= 3 ? Integer.parseInt(args[2]) : 30
        );
    }
    private void blockDisplay(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§c/shopdisplay block <loot table> <price>");
            return;
        }

        try {
            Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid price.");
            return;
        }

        player.getLocation().getBlock().setType(Material.CHEST);
        Chest chest = (Chest) player.getLocation().getBlock().getState();
        chest.setCustomName("§a§l" + args[1] + " §e FOR " + args[2] + " COINS");
        DataContainer dataContainer = new DataContainer(chest);
        dataContainer.setString("shopdisplay", args[1] + "," + args[2]);
    }
}
