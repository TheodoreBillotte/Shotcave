package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.loots.ILootTableManager;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public interface IGameLivingEntity extends IGameEntity {

    int getDamage();

    double getSpeed();
    double getMaxHealth();
    double getHealth();
    double getKnockback();

    boolean isShowHP();
    boolean isFrozen();
    boolean isPetrolled();

    LivingEntity getLivingEntity();
    ILootTableManager getLootTableManager();

    /*
    *   If true, the entity will be an Enemy
    *   If false, the entity will be an Ally
    */
    boolean isEnemy();
    boolean isAlly();
    boolean isAlly(Entity entity);


    /*
    *   Particles that will be spawned around the entity
    */
    Particle getParticle();


    void setBaseSpeed();
    void setSpeed(double speed);
    void setPetrolled(boolean petrolled);
    void setFrozen(boolean iced);
    void setHealth(double health);
    void setShowHP(boolean showHP);

    void addHealth(double health);

    void subHealth(double health);

    boolean kill(@Nullable IGamePlayer gamePlayer, DamageReason reason);

    void damage(@Nullable Entity attacker, double amount, DamageReason reason);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage);

    void knockback(@Nullable Entity attacker);
    void knockback(@Nullable Entity attacker, double multiplier);
    ExtraDamageInfo computeExtraDamage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);

    boolean isDamageInteractionLegal(@Nullable Entity attacker, @Nullable Location hitLocation);
    boolean isDamageInteractionLegal(@Nullable Entity attacker);

    void updateName();
    void applyIceEffect(Weapon weapon);
    void applyPetrolEffect(Weapon weapon);

    boolean checkHeadshot(Location hitLocation);

}
