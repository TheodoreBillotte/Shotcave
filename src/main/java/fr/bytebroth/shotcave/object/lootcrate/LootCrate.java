package fr.bytebroth.shotcave.object.lootcrate;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.api.object.lootcrate.ILootCrate;
import fr.bytebroth.shotcave.object.GameObject;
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
