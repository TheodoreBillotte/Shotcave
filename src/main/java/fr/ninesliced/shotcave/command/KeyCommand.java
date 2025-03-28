package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class KeyCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        int amount = (args.length >= 1) ? Integer.parseInt(args[0]) : 1;
        boolean dropFlag = (args.length >= 2) && (args[1].equals("@drop"));

        if (args.length >= 3) {
            return false;
        }

        if (dropFlag) {
            IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);

            if (gamePlayer == null) {
                player.sendMessage(Text.get("command.game.not-in-game"));
                return false;
            }

            player.sendMessage("§aDropping key item (" + amount + ")");
            CollectibleManager.getInstance().dropKeyItem(gamePlayer.getGame(), player.getLocation(), amount);
        } else {
            player.sendMessage("§aGiving key item (" + amount + ")");
            ItemStack item = CollectibleManager.getInstance().getKeyItem(amount);
            player.getInventory().addItem(item);
        }

        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 2) {
            return GameUtil.getCommandCompletions(args[0], "@drop");
        }
        return null;
    }
}
