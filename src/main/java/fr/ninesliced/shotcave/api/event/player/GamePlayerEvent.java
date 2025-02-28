package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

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
