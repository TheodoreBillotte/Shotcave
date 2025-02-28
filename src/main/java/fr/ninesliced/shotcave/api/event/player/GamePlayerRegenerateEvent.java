package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.collectible.ICollectible;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerRegenerateEvent extends GamePlayerEvent {
    private final ICollectible collectible;
    private final int amount;

    public GamePlayerRegenerateEvent(IGamePlayer gamePlayer, ICollectible collectible, int amount) {
        super(gamePlayer);
        this.collectible = collectible;
        this.amount = amount;
    }

    public ICollectible getCollectible() {
        return collectible;
    }

    public int getAmount() {
        return amount;
    }
}
