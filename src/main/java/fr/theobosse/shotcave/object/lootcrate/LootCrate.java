package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.lootcrate.ILootCrate;
import fr.theobosse.shotcave.object.GameObject;
import org.bukkit.block.Block;

public class LootCrate extends GameObject implements ILootCrate {
    private final LootCrateConfig config;
    private final Block block;

    public LootCrate(IGame game, LootCrateConfig config, Block block) {
        super(game);

        this.config = config;
        this.block = block;
    }

    @Override
    public void open(IGameEntity opener) {
        this.getConfig().open(this.getBlock(), opener);
    }

    @Override
    public LootCrateConfig getConfig() {
        return config;
    }

    @Override
    public Block getBlock() {
        return block;
    }
}
