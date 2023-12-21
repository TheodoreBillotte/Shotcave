package fr.theobosse.shotcave.api.event.entities;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.event.game.GameEvent;

public class GameEntityEvent extends GameEvent {
    private final IGameConfigurableEntity gameEntity;

    public GameEntityEvent(IGameConfigurableEntity gameEntity) {
        super(gameEntity.getGame());
        this.gameEntity = gameEntity;
    }

    public IGameConfigurableEntity getGameEntity() {
        return gameEntity;
    }
}
