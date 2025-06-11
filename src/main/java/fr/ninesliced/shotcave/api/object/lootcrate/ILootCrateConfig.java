package fr.ninesliced.shotcave.api.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

public interface ILootCrateConfig extends IModuleContainer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    /**
     * @return The ID of this loot crate
     */
    String getId();

    /**
     * @return The ID of the loot table associated with this loot crate
     */
    String getLootTableId();

    /**
     * @return The loot table associated with this loot crate, or NULL
     */
    @Nullable
    ILootTableContainer getLootTable();

    /**
     * @return The block's material associated with this loot table
     */
    Material getBlockMaterial();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    /**
     * Opens the loot crate associated with the given block.
     *
     * @param lootcrate The block to open
     * @param opener    The LivingEntity opening this loot crate
     * @param damage
     * @param cause
     * @param weapon
     */
    void open(ILootCrate lootcrate, IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon);

    /**
     * Creates a loot crate in the world at the given Location.
     *
     * @param loc   The location of the loot crate
     * @param level
     */
    void create(IGame game, Location loc, ILevel level);
}
