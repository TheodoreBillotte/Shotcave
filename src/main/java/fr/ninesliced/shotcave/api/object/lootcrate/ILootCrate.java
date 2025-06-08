package fr.ninesliced.shotcave.api.object.lootcrate;

import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.IGameObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import org.bukkit.block.Block;

public interface ILootCrate extends IGameObject, IModularObject {
    ILootCrateConfig getConfig();
    void open(IGameEntity opener);

    Block getBlock();
    ILevel getLevel();
}
