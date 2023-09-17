package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ShopDisplayCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length == 0) {
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            ShopDisplay.spawn(player.getLocation(), itemStack, 30);
        } else if (args.length >= 2) {
            switch (args[0]) {
                case "spawn" -> spawnDisplay(player, args);
                case "block" -> blockDisplay(player, args);
            }
        }

        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return GameUtil.getCommandCompletions(args[0], "spawn", "block");
        } else if (args.length == 2) {
            YamlConfiguration config = Configs.getConfig("loots");
            if (config == null) return null;
            return GameUtil.getCommandCompletions(args[1], config.getKeys(false));
        }
        return null;
    }

    private void spawnDisplay(Player player, String[] args) {
        LootTableManager lootTable = new LootTableManager(args[1]);
        ArrayList<ItemStack> itemStacks = lootTable.getRandomItems();
        if (itemStacks.isEmpty()) {
            player.sendMessage("§cEmpty loot table.");
            return;
        }
        ShopDisplay.spawn(
                player.getLocation(),
                itemStacks.get(0),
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
        DataManager dataManager = new DataManager(chest);
        dataManager.setString("shopdisplay", args[1] + "," + args[2]);
    }
}
