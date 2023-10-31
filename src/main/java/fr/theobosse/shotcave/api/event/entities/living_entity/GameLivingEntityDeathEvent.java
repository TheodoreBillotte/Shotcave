package fr.theobosse.shotcave.api.event.entities.living_entity;

import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import jline.internal.Nullable;

public class GameLivingEntityDeathEvent extends GameLivingEntityEvent {


    private final IGamePlayer killer;
    private final DamageReason reason;

    public GameLivingEntityDeathEvent(IGameLivingEntity gameLivingEntity, @Nullable IGamePlayer killer, DamageReason reason) {
        super(gameLivingEntity);
        this.killer = killer;
        this.reason = reason;
    }

    @Nullable
    public IGamePlayer getKiller() {
        return killer;
    }

    public DamageReason getReason() {
        return reason;
    }
}
