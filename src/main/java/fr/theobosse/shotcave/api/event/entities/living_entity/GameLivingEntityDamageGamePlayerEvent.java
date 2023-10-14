package fr.theobosse.shotcave.api.event.entities.living_entity;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.IGamePlayer;

public class GameLivingEntityDamageGamePlayerEvent extends GameLivingEntityEvent {
    private final IGamePlayer victim;
    private double damage;

    public GameLivingEntityDamageGamePlayerEvent(IGameLivingEntity gameLivingEntity, IGamePlayer victim, double damage) {
        super(gameLivingEntity);
        this.victim = victim;
        this.damage = damage;
    }

    public IGamePlayer getVictim() {
        return victim;
    }

    public double getDamage() {
        return damage;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }
}
