package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShopDisplayCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        ItemStack itemStack = player.getInventory().getItemInMainHand();

        ShopDisplay.spawn(player.getLocation(), GameManager.getGame(player), itemStack, 30);

        return true;
    }

}
