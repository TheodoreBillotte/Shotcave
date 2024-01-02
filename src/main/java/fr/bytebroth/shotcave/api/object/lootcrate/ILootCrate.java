package fr.bytebroth.shotcave.api.object.lootcrate;

import fr.bytebroth.shotcave.api.object.IGameObject;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import org.bukkit.block.Block;

public interface ILootCrate extends IGameObject {
    ILootCrateConfig getConfig();
    void open(IGameEntity opener);

    Block getBlock();
}
