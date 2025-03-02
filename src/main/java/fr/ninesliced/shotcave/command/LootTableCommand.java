package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class LootTableCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length == 0)
            return false;

        IGame game = GameManager.getInstance().getGame(player);
        LootTableContainer lootTable = new LootTableContainer(args[0]);
        lootTable.dropRandomItems(game, player.getLocation(), true);
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return GameUtil.getCommandCompletions(args[0], Objects.requireNonNull(Configs.getConfig("loottables")).getKeys(false));
    }
}
