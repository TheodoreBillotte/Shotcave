package fr.theobosse.shotcave.api.object.lootcrate;

import fr.theobosse.shotcave.api.object.IGameObject;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.block.Block;

public interface ILootCrate extends IGameObject {
    ILootCrateConfig getConfig();
    void open(IGameEntity opener);

    Block getBlock();
}
