package fr.bytebroth.shotcave.api.event.player;

import fr.bytebroth.shotcave.api.event.game.GameEvent;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;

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
