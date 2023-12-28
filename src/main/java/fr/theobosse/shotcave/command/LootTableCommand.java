package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.translation.Text;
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

        IGame game = ShotcaveGameManager.getGameStatic(player);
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
