package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Ammo;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class AmmoCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("§cVous ne pouvez pas donner d'item à la console !");
            return false;
        }

        if (args.length > 2) {
            commandSender.sendMessage("Invalid number of arguments");
            return false;
        }

        Player target = null;

        try {
            Integer.parseInt(args[0]);
        } catch(NumberFormatException e){
            commandSender.sendMessage(String.format("§cNombre invalide: '%s'", args[0]));
            return false;
        }
        int amount = Integer.parseInt(args[0]);

        if (args.length == 2) {
            if (args[1].equals("@drop")) {
                Ammo.dropItem(((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);

        } else if (args.length == 1) {
            target = (Player) commandSender;

        } else {
            amount = 1;
            target = (Player) commandSender;
        }

        if (target == null) {
            commandSender.sendMessage(String.format("§cInvalid target: '%s'", args[1]));
            return false;
        }

        ItemStack item = Ammo.getItem(amount);
        target.getInventory().setItem(8, item);

        return true;
    }

}
