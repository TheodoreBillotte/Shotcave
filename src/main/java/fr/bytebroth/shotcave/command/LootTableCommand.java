package fr.bytebroth.shotcave.command;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.game.loot.LootTableContainer;
import fr.bytebroth.shotcave.manager.GameManager;
import fr.bytebroth.shotcave.tool.Configs;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.translation.Text;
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

        IGame game = GameManager.getGameStatic(player);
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
