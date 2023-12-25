package fr.theobosse.shotcave.generation.roomblock;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.theobosse.shotcave.object.lootcrate.LootCrateConfig;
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
        ILootCrateConfig lootCrateConfig = LootCrateManager.getLootCrate(data);
        if (lootCrateConfig == null) return;
        lootCrateConfig.create(game, loc);
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof TileState tileState)) {
            return null;
        }
        DataContainer dataContainer = new DataContainer(tileState);
        if (!dataContainer.containsString("type"))
            return null;
        if (!dataContainer.getString("type").equals("loot-crate-room-block"))
            return null;
        if (!dataContainer.containsString("loot-crate-id"))
            return null;

        ILootCrateConfig lootCrateConfig = LootCrateManager.getLootCrate(dataContainer.getString("loot-crate-id"));

        if (lootCrateConfig == null) return null;
        return lootCrateConfig.getId();
    }
}
