package fr.theobosse.shotcave.api.event.entities;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;

public class GameEntitySpawnEvent extends GameEntityEvent {
    public GameEntitySpawnEvent(IGameConfigurableEntity gameEntity) {
        super(gameEntity);
    }
}
