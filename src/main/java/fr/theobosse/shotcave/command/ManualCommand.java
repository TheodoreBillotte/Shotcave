package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.GameMenu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ManualCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        GameMenu menu = new GameMenu(player, 6);
        menu.getInventory().setItem(0, new ItemStack(Material.DIRT, 1));
        menu.getInventory().setItem(8, new ItemStack(Material.GOLD_BLOCK, 1));
        player.openInventory(menu.getInventory());

        return true;
    }

}
