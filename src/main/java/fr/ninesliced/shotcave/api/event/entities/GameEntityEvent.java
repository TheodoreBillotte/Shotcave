package fr.ninesliced.shotcave.api.event.entities;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;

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
