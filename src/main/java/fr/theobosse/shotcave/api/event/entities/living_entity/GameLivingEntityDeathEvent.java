package fr.theobosse.shotcave.api.event.entities.living_entity;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import jline.internal.Nullable;

public class GameLivingEntityDeathEvent extends GameLivingEntityEvent {


    private final IGamePlayer killer;

    public GameLivingEntityDeathEvent(IGameLivingEntity gameLivingEntity, @Nullable IGamePlayer killer) {
        super(gameLivingEntity);
        this.killer = killer;
    }

    @Nullable
    public IGamePlayer getKiller() {
        return killer;
    }
}
