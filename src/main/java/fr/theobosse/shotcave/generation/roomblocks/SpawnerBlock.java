package fr.theobosse.shotcave.generation.roomblocks;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.game.PendingEnemy;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.DataManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.joml.Vector3i;

public class SpawnerBlock implements IRoomBlock {

    @Override
    public String getNamespace() {
        return "spawner";
    }

    @Override
    public void spawnBlock(IGame game, ILevel level, Location loc, String data, Vector3i pos) {
        loc.getBlock().setType(Material.AIR);
        MobConfig enemy = MobConfig.getConfigEntity(data);
        if (enemy == null) return;
        game.addPendingEnemy(level, new PendingEnemy(enemy, loc.clone().add(.5, 0, .5)));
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
