package fr.theobosse.shotcave.api.object.lootcrate;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.block.Block;

public interface ILootCrate {
    ILootCrateConfig getConfig();
    void open(IGameEntity opener);

    Block getBlock();
}
