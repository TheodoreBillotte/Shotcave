package fr.ninesliced.shotcave.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.block.Block;

public class LootCrate extends GameObject implements ILootCrate {
    private final LootCrateConfig config;
    private final Block block;
    private final ILevel level;

    private final ContextVariables contextVariables;

    public LootCrate(IGame game, LootCrateConfig config, Block block, ILevel level) {
        super(game);

        this.config = config;
        this.block = block;
        this.level = level;

        this.contextVariables = new ContextVariables();
        setVariables(contextVariables, "lootcrate");
    }

    @Override
    public void open(IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon) {
        this.getConfig().open(this, opener, damage, cause, weapon);
    }

    @Override
    public LootCrateConfig getConfig() {
        return config;
    }

    @Override
    public Block getBlock() {
        return block;
    }

    @Override
    public ILevel getLevel() {
        return level;
    }

    @Override
    public ContextVariables getContextVariables() {
        return this.contextVariables;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setString(id + "_id", this.getConfig().getId());
        contextVariables.setString(id + "_table_id", this.getConfig().getLootTableId());
        contextVariables.setString(id + "_block_material", this.getConfig().getBlockMaterial().name());
        contextVariables.setInt(id + "_x", this.getBlock().getX());
        contextVariables.setInt(id + "_y", this.getBlock().getY());
        contextVariables.setInt(id + "_z", this.getBlock().getZ());
    }
}
