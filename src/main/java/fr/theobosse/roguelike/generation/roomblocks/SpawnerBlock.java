package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.joml.Vector3i;

public class SpawnerBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "spawner";
    }

    @Override
    public void spawnBlock(Game game, Level level, Location loc, String data, Vector3i pos) {
        loc.getBlock().setType(Material.AIR);
        Enemy enemy = Enemy.getEnemy(data);
        if (enemy == null) return;
        game.addPendingEnemy(level, new Game.PendingEnemy(enemy, loc.clone().add(.5, 0, .5)));
        DebugUtil.info("SpawnerBlock.spawnBlock: Spawned " + enemy.getName() + " at " + TextUtil.locationToText(loc));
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
