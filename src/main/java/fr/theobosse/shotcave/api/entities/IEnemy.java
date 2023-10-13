package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import org.bukkit.Location;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IEnemy extends IGameLivingEntity {

    IEnemy getEnemyDeathSpawn();
    int getMinEnemyDeathSpawn();
    int getMaxEnemyDeathSpawn();
    boolean doDeathSpawn();

    double getRange();
    double getHeadSize();
    boolean requiresHeadshot();

    Entity spawn(Location loc);
    Entity spawn(Location loc, boolean isBoss);
    Entity spawn(Location loc, IGame game);
    Entity spawn(Location loc, IGame game, boolean isImportant);
    Entity spawn(Location loc, LivingEntity summoner);
    Entity spawn(Location loc, IGame game, LivingEntity summoner);
    Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner);
    Entity spawn(Location loc, IGame game, boolean isBoss, LivingEntity summoner, boolean isImportant);

    void setBaseSpeed(@Nullable IGame game, Mob mob);
    void setSpeed(IGame game, Mob mob, double speed);
    boolean kill(Entity entity);

    void damage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason);
    void damage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);
    void damage(@NotNull Damageable victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage);
    ExtraDamageInfo computeExtraDamage(@NotNull Entity victim, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);

    void updateName(Entity entity);
    void applyIceEffect(Entity victim, Weapon weapon);
    void applyPetrolEffect(Entity victim, Weapon weapon);

    boolean checkHeadshot(Entity victim, Location hitLocation);

}
