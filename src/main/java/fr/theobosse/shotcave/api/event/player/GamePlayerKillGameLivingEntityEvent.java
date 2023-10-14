package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;

public class GamePlayerKillGameLivingEntityEvent extends GamePlayerEvent {
    private final IGameLivingEntity gameLivingEntity;

    public GamePlayerKillGameLivingEntityEvent(IGamePlayer gamePlayer, IGameLivingEntity gameLivingEntity) {
        super(gamePlayer);
        this.gameLivingEntity = gameLivingEntity;
    }

    public IGameLivingEntity getGameLivingEntity() {
        return gameLivingEntity;
    }
}
