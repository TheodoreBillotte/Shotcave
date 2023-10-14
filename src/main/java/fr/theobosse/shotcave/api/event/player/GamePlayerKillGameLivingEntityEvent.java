package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.objects.weapons.Weapon;

public class GamePlayerKillGameLivingEntityEvent extends GamePlayerEvent {
    private final IGameLivingEntity gameLivingEntity;
    private final Weapon weapon;

    public GamePlayerKillGameLivingEntityEvent(IGamePlayer gamePlayer, IGameLivingEntity gameLivingEntity, Weapon weapon) {
        super(gamePlayer);
        this.gameLivingEntity = gameLivingEntity;
        this.weapon = weapon;
    }

    public IGameLivingEntity getGameLivingEntity() {
        return gameLivingEntity;
    }

    public Weapon getWeapon() {
        return weapon;
    }
}
