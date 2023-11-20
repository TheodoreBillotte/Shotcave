package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.tools.DataContainer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PurgeCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cCommand must be run by a player!");
            return false;
        }

        boolean killFlag = args.length >= 1 && args[0].equals("kill");
        boolean countFlag = args.length >= 1 && args[0].equals("count");

        int numEntities = 0;
        for (Entity entity : player.getWorld().getEntities()) {
            if (!(entity instanceof Player)) {
                numEntities += 1;
                if (countFlag)
                    continue;

                if (killFlag && entity instanceof Damageable damageable) {
                    damageable.setHealth(0.0);
                } else {
                    DataContainer dataContainer = new DataContainer(entity);
                    if (dataContainer.containsString("game")) {
                        IGame game = ShotcaveGameManager.getGameStatic(dataContainer.getString("game"));
                        if (game != null) {
                            game.getEntities().remove(entity);
                            if (dataContainer.containsBoolean("is-important") && dataContainer.getBoolean("is-important"))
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

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return GameUtil.getCommandCompletions(args[0], "kill", "count");
        }
        return null;
    }
}
