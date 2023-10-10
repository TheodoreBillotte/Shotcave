package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.loots.ILootTableManager;
import org.bukkit.Particle;

public interface IGameLivingEntity extends IGameEntity {

    double getSpeed();
    int getDamage();
    double getMaxHealth();
    double getKnockback();
    boolean isShowHP();

    ILootTableManager getLootTableManager();

    /*
    *   If true, the entity will be an Enemy
    *   If false, the entity will be an Ally
    */
    boolean isMean();


    /*
    *   Particles that will be spawned around the entity
    */
    Particle getParticle();

}
