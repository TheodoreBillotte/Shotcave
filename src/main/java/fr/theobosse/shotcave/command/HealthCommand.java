package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class HealthCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("§cCommand must run by a player!");
            return false;
        }

        if (args.length > 2) {
            commandSender.sendMessage("Invalid number of arguments. Type /help health for usage");
            return false;
        }

        Player target;
        if (args.length == 0) {
            // Set to max health
            Player player = ((Player) commandSender);
            IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(player);
            if (gamePlayer == null) {
                commandSender.sendMessage(Text.get("command.game.not-in-game"));
                return false;
            }
            player.setHealth(EntityUtil.getMaxHeath(player));
            return true;
        }

        try {
            Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            commandSender.sendMessage(String.format("§cInvalid number: '%s'", args[0]));
            return false;
        }
        int amount = Integer.parseInt(args[0]);

        if (args.length == 2) {
            if (args[1].equals("@drop")) {
                IGamePlayer gamePlayer = ShotcaveGameManager.getGamePlayerStatic(((Player) commandSender));

                if (gamePlayer == null) {
                    commandSender.sendMessage(Text.get("command.game.not-in-game"));
                    return false;
                }

                CollectibleManager.dropHealthItem(gamePlayer.getGame(), ((Player) commandSender).getLocation(), amount);
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
        } else
            target = (Player) commandSender;

        if (target == null) {
            commandSender.sendMessage(String.format("§cInvalid target: '%s'", args[1]));
            return false;
        }

        ItemStack item = CollectibleManager.getHealthItem();
        target.getInventory().setItem(8, item);

        return true;
    }

}
