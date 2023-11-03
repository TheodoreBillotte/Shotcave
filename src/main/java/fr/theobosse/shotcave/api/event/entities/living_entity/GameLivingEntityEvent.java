package fr.theobosse.shotcave.api.event.entities.living_entity;

import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;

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
