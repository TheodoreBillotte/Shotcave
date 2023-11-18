package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.objects.collectibles.CollectibleManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class MoneyCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("§cCommand must run by a player!");
            return false;
        }
        if (args.length > 2) {
            commandSender.sendMessage("Invalid number of arguments. Type /help heamoneylth for usage");
            return false;
        }

        Player target;

        try {
            Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            commandSender.sendMessage(String.format("§cInvalid number: '%s'", args[0]));
            return false;
        }
        int amount = Integer.parseInt(args[0]);

        if (args.length == 2) {
            if (args[1].equals("@drop")) {
                CollectibleManager.dropMoneyItem(((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
        } else
            target = (Player) commandSender;

        if (target == null) {
            commandSender.sendMessage(String.format("§cInvalid target: '%s'", args[1]));
            return false;
        }

        ItemStack item = CollectibleManager.getMoneyItem(amount);
        target.getInventory().setItem(8, item);

        IGame game = GameManager.getGame(target);
        if (game == null) {
            commandSender.sendMessage("§cTarget is not in a game.");
        }

        return true;
    }

}
