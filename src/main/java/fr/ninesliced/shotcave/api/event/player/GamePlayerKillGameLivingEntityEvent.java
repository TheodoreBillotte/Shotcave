package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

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
