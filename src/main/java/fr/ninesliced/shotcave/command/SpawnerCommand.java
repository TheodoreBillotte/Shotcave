package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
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
        IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(args[0]);
        if (enemy == null) {
            player.sendMessage("§cInvalid enemy id.");
            return true;
        }

        Block block = player.getLocation().getBlock();
        block.setType(Material.SPAWNER);
        TileState tileState = (TileState) block.getState();
        DataContainer dataContainer = new DataContainer(tileState);
        dataContainer.setString("type", "spawner");
        dataContainer.setString("spawner-id", enemy.getId());

        CreatureSpawner spawner = (CreatureSpawner) block.getBlockData();
        spawner.setSpawnedType(enemy.getEntityType());
        spawner.setDelay(0);
        spawner.setSpawnCount(0);
        spawner.setSpawnRange(0);
        spawner.update();
        return true;
    }
}
