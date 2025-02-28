package fr.ninesliced.shotcave.api.event.entities;

import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;

public class GameEntitySpawnEvent extends GameEntityEvent {
    public GameEntitySpawnEvent(IGameConfigurableEntity gameEntity) {
        super(gameEntity);
    }
}
