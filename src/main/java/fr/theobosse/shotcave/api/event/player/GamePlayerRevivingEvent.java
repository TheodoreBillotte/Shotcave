package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;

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
