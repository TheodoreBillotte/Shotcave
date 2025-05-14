package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.jetbrains.annotations.Nullable;

public class GamePlayerDeathEvent extends GamePlayerEvent {
    private final IGameLivingEntity killer;

    public GamePlayerDeathEvent(IGamePlayer gamePlayer, IGameLivingEntity killer) {
        super(gamePlayer);
        this.killer = killer;
    }

    @Nullable
    public IGameLivingEntity getKiller() {
        return killer;
    }
}
