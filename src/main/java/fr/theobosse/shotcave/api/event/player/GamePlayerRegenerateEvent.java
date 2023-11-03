package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.collectibles.Collectible;

public class GamePlayerRegenerateEvent extends GamePlayerEvent {
    private final Collectible collectible;
    private final int amount;

    public GamePlayerRegenerateEvent(IGamePlayer gamePlayer, Collectible collectible, int amount) {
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
}
