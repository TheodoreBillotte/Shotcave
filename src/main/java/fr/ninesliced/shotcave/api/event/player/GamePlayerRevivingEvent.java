package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerRevivingEvent extends GamePlayerEvent {


    private final IGamePlayer ally;
    private final long remainingTime;

    public GamePlayerRevivingEvent(IGamePlayer gamePlayer, IGamePlayer ally, long remainingTime) {
        super(gamePlayer);
        this.ally = ally;
        this.remainingTime = remainingTime;
    }

    public IGamePlayer getAlly() {
        return ally;
    }

    public long getRemainingTime() {
        return remainingTime;
    }
}
