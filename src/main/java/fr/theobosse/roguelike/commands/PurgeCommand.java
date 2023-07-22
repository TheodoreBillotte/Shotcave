package fr.theobosse.roguelike.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PurgeCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("§cVous ne pouvez pas donner d'item à la console !");
            return false;
        }

        Player player = (Player) commandSender;
        int numEntities = 0;
        for (Entity entity: player.getWorld().getEntities()) {
            if (!(entity instanceof Player)) {
                numEntities += 1;
                entity.remove();
            }
        }
        player.sendMessage("§6Removed " + numEntities + " entities.");
        return true;
    }

}
