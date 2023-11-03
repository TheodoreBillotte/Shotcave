package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.event.enums.DamageReason;

public class GamePlayerKillGameLivingEntityEvent extends GamePlayerEvent {
    private final IGameLivingEntity gameLivingEntity;
    private final DamageReason reason;

    public GamePlayerKillGameLivingEntityEvent(IGamePlayer gamePlayer, IGameLivingEntity gameLivingEntity, DamageReason reason) {
        super(gamePlayer);
        this.gameLivingEntity = gameLivingEntity;
        this.reason = reason;
    }

    public IGameLivingEntity getGameLivingEntity() {
        return gameLivingEntity;
    }

    public DamageReason getReason() {
        return reason;
    }
}
