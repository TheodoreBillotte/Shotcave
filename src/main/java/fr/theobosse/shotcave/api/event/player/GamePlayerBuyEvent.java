package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.collectibles.Collectible;

public class GamePlayerBuyEvent extends GamePlayerEvent {
    private final Collectible boughtCollectible;
    private final int price;

    public GamePlayerBuyEvent(IGamePlayer gamePlayer, Collectible boughtCollectible, int price) {
        super(gamePlayer);
        this.boughtCollectible = boughtCollectible;
        this.price = price;
    }

    public Collectible getBoughtCollectible() {
        return boughtCollectible;
    }

    public int getPrice() {
        return price;
    }
}
