package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.objects.lootcrates.ILootCrate;
import net.minecraft.world.level.block.Block;

public class GamePlayerOpenLootCrateEvent extends GamePlayerEvent {
    private final ILootCrate lootCrate;
    private final Block block;

    public GamePlayerOpenLootCrateEvent(IGamePlayer gamePlayer, ILootCrate lootCrate, Block block) {
        super(gamePlayer);
        this.lootCrate = lootCrate;
        this.block = block;
    }

    public ILootCrate getLootCrate() {
        return lootCrate;
    }

    public Block getBlock() {
        return block;
    }
}
