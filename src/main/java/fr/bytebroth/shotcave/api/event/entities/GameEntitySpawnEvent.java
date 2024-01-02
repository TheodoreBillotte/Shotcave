package fr.bytebroth.shotcave.api.event.entities;

import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;

public class GameEntitySpawnEvent extends GameEntityEvent {
    public GameEntitySpawnEvent(IGameConfigurableEntity gameEntity) {
        super(gameEntity);
    }
}
