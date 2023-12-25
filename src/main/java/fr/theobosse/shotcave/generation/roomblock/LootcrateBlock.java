package fr.theobosse.shotcave.generation.roomblock;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.object.lootcrate.LootCrate;
import fr.theobosse.shotcave.object.lootcrate.LootCrateManager;
import fr.theobosse.shotcave.tool.DataContainer;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.joml.Vector3i;

public class LootcrateBlock implements IRoomBlock {

    @Override
    public String getNamespace() {
        return "lootcrate";
    }

    @Override
    public void spawnBlock(IGame game, ILevel level, Location loc, String data, Vector3i pos) {
        LootCrate lootCrate = LootCrateManager.getLootCrate(data);
        if (lootCrate == null) return;
        lootCrate.create(game, loc);
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof TileState tileState)) {
            return null;
        }
        DataContainer dataContainer = new DataContainer(tileState);
        if (!dataContainer.containsString("type"))
            return null;
        if (!dataContainer.getString("type").equals("loot-crate"))
            return null;
        if (!dataContainer.containsString("loot-crate-id"))
            return null;

        LootCrate lootCrate = LootCrateManager.getLootCrate(dataContainer.getString("loot-crate-id"));

        if (lootCrate == null) return null;
        return lootCrate.getId();
    }
}
