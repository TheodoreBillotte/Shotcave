package fr.ninesliced.shotcave.generation.roomblock;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.game.PendingEnemy;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.DataContainer;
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
        IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(data);
        if (enemy == null) return;
        game.addPendingEnemy(level, new PendingEnemy(enemy, loc.clone().add(.5, 0, .5)));
    }

    @Override
    public String getData(Block block) {
        if (!block.getType().equals(Material.SPAWNER)) return null;
        TileState state = (TileState) block.getState();
        DataContainer data = new DataContainer(state);
        String type = data.getString("type");
        if (type == null || !type.equals("spawner")) return null;
        return data.getString("spawner-id");
    }

}
