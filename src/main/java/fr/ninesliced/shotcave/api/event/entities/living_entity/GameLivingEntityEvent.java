package fr.ninesliced.shotcave.api.event.entities.living_entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;

public class GameLivingEntityEvent extends GameEntityEvent {
    private final IGameLivingEntity gameLivingEntity;

    public GameLivingEntityEvent(IGameLivingEntity gameLivingEntity) {
        super(gameLivingEntity);
        this.gameLivingEntity = gameLivingEntity;
    }

    public IGameLivingEntity getGameLivingEntity() {
        return gameLivingEntity;
    }
}
