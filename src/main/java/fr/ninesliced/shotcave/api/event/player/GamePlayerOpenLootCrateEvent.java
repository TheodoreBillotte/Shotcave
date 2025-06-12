package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;

public class GamePlayerOpenLootCrateEvent extends GamePlayerEvent implements Cancellable {
    private final ILootCrate lootCrate;
    private boolean cancel = false;

    public GamePlayerOpenLootCrateEvent(IGamePlayer gamePlayer, ILootCrate lootCrate) {
        super(gamePlayer);
        this.lootCrate = lootCrate;
    }

    public ILootCrate getLootCrate() {
        return lootCrate;
    }

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
    }
}
