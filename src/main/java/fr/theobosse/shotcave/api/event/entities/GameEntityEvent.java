package fr.theobosse.shotcave.api.event.entities;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.event.game.GameEvent;

public class GameEntityEvent extends GameEvent {
    private final IGameEntity gameEntity;

    public GameEntityEvent(IGameEntity gameEntity) {
        super(gameEntity.getGame());
        this.gameEntity = gameEntity;
    }

    public IGameEntity getGameEntity() {
        return gameEntity;
    }
}
