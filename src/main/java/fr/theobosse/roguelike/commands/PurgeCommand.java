package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PurgeCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cCommand must be run by a player!");
            return false;
        }

        boolean killFlag = args.length >= 1 && args[0].equals("kill");

        int numEntities = 0;
        for (Entity entity : player.getWorld().getEntities()) {
            if (!(entity instanceof Player)) {
                numEntities += 1;

                if (killFlag && entity instanceof Damageable damageable) {
                    damageable.setHealth(0.0);
                } else {
                    DataManager dataManager = new DataManager(entity);
                    if (dataManager.containsString("game")) {
                        Game game = GameManager.getGame(dataManager.getString("game"));
                        if (game != null) {
                            game.getEntities().remove(entity);
                            if (dataManager.containsBoolean("is-important") && dataManager.getBoolean("is-important"))
                                game.subRemainingMobs(1);
                        }
                    }
                    entity.remove();
                }
            }
        }
        for (Player worldPlayer : player.getWorld().getPlayers()) {
            worldPlayer.sendMessage("§6Removed " + numEntities + " entities.");
        }
        return true;
    }

}
