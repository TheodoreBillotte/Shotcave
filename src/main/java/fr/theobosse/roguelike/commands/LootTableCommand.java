package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.GameUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LootTableCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length == 0)
            return false;

        LootTableManager lootTable = new LootTableManager(args[0]);
        if (lootTable == null)
            player.sendMessage("§cLoot table is null");

        lootTable.dropRandomItems(player.getLocation(), true);
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return GameUtil.getCommandCompletions(args[0], Configs.getConfig("loots").getKeys(false));
    }
}
