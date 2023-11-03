package fr.theobosse.shotcave.api.event.entities;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;

public class GameEntitySpawnEvent extends GameEntityEvent {
    public GameEntitySpawnEvent(IGameEntity gameEntity) {
        super(gameEntity);
    }
}
