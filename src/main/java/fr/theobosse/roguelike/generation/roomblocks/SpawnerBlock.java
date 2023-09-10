package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.joml.Vector3i;

import java.util.Random;

public class SpawnerBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "spawner";
    }

    @Override
    public void spawnBlock(Level level, Location loc, String data, Vector3i pos, Random random) {
        Enemy enemy = Enemy.getEnemy(data);
        if (enemy == null) return;
        enemy.spawn(loc); //TODO: add to game?
    }

    @Override
    public String getData(Block block) {
        if (!block.getType().equals(Material.SPAWNER)) return null;
        TileState state = (TileState) block.getState();
        DataManager data = new DataManager(state);
        String type = data.getString("type");
        if (type == null || !type.equals("spawner")) return null;
        return data.getString("spawner-id");
    }

}
