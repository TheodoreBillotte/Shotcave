package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import org.bukkit.entity.Item;
import org.bukkit.event.Cancellable;

public class GamePlayerDropEvent extends GamePlayerEvent implements Cancellable {
    private final Collectible collectible;
    private final Item dropItem;
    private boolean cancel = false;

    public GamePlayerDropEvent(IGamePlayer gamePlayer, Collectible collectible, Item dropItem) {
        super(gamePlayer);
        this.collectible = collectible;
        this.dropItem = dropItem;
    }

    public Item getDropItem() {
        return dropItem;
    }

    public Collectible getCollectible() {
        return collectible;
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
