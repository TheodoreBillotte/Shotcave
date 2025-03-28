package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.object.collectible.Collectible;
import org.bukkit.event.Cancellable;

public class GamePlayerPickUpCollectibleEvent extends GamePlayerEvent implements Cancellable {
    private final Collectible collectible;
    private final int amount;
    private boolean cancel;

    public GamePlayerPickUpCollectibleEvent(IGamePlayer gamePlayer, Collectible collectible, int amount) {
        super(gamePlayer);

        this.collectible = collectible;
        this.amount = amount;
    }

    public Collectible getCollectible() {
        return collectible;
    }

    public int getAmount() {
        return amount;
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
