package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import net.minecraft.world.level.block.SpawnerBlock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SpawnerCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return false;

        if (args.length != 1) return false;
        Enemy enemy = Enemy.getEnemy(args[0]);
        if (enemy == null) {
            player.sendMessage("§cInvalid enemy id.");
            return true;
        }

        Block block = player.getTargetBlock(null, 10);
        block.setType(Material.SPAWNER);
        TileState tileState = (TileState) block.getState();
        DataManager dataManager = new DataManager(tileState);
        dataManager.setString("type", "spawner");
        dataManager.setString("spawner-id", enemy.getId());

        CreatureSpawner spawner = (CreatureSpawner) block.getBlockData();
        spawner.setSpawnedType(enemy.getEntityType());
        spawner.setDelay(0);
        spawner.setSpawnCount(0);
        spawner.setSpawnRange(0);
        spawner.update();
        return true;
    }
}
