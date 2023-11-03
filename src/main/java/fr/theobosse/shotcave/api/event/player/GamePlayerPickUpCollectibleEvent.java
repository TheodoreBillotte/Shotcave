package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import org.bukkit.event.Cancellable;

public class GamePlayerPickUpCollectibleEvent extends GamePlayerEvent implements Cancellable {
    private boolean cancel;

    public GamePlayerPickUpCollectibleEvent(IGamePlayer gamePlayer, Collectible collectible, int amount) {
        super(gamePlayer);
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
