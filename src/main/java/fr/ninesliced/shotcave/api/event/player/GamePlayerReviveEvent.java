package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerReviveEvent extends GamePlayerEvent {
    private final IGamePlayer ally;

    public GamePlayerReviveEvent(IGamePlayer gamePlayer, IGamePlayer ally) {
        super(gamePlayer);
        this.ally = ally;
    }

    public IGamePlayer getAlly() {
        return ally;
    }
}
