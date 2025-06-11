package fr.ninesliced.shotcave.api.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.IGameObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.block.Block;

public interface ILootCrate extends IGameObject, IModularObject {
    ILootCrateConfig getConfig();
    void open(IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon);

    Block getBlock();
    ILevel getLevel();
}
