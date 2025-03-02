package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameUtil;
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
                    IGameEntity gameEntity = GameManager.getInstance().getGameEntity(entity);
                    if (gameEntity != null)
                        gameEntity.remove();
                    entity.remove();
                }
            }
        }
        if (countFlag) {
            player.sendMessage("§6There are " + numEntities + " purgable entities in the world.");
            return true;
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
