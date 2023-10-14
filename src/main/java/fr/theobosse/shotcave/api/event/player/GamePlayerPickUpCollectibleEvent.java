package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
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

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
    }
}
