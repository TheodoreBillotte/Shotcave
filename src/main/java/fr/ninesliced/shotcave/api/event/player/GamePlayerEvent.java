package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerEvent extends GameLivingEntityEvent {
    private final IGamePlayer gamePlayer;

    public GamePlayerEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
        this.gamePlayer = gamePlayer;
    }

    public IGamePlayer getGamePlayer() {
        return gamePlayer;
    }
}
