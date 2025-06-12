package fr.ninesliced.shotcave.api.event.lootcrate;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import org.bukkit.event.Cancellable;

public class GameLootCrateOpenEvent extends GameLootCrateEvent implements Cancellable {
    private boolean loot = true;
    private boolean cancelled = false;

    public GameLootCrateOpenEvent(IGame game, ILootCrate lootCrate, IGameEntity opener) {
        super(game, lootCrate, opener);
    }

    public boolean shouldLoot() {
        return loot;
    }

    public void setLoot(boolean loot) {
        this.loot = loot;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
