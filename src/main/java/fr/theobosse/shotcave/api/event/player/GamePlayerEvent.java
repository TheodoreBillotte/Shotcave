package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.event.game.GameEvent;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerEvent extends GameEvent {
    private final IGamePlayer gamePlayer;

    public GamePlayerEvent(IGamePlayer gamePlayer) {
        super(gamePlayer.getGame());
        this.gamePlayer = gamePlayer;
    }

    public IGamePlayer getGamePlayer() {
        return gamePlayer;
    }
}
