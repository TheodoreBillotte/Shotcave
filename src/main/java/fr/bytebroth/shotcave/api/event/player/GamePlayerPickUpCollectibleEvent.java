package fr.bytebroth.shotcave.api.event.player;

import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.object.collectible.Collectible;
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
