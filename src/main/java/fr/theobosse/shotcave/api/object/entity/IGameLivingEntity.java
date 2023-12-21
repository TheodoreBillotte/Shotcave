package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import fr.theobosse.shotcave.api.object.ExtraDamageInfo;
import fr.theobosse.shotcave.api.chemistry.Element;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.object.armor.Armor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

public interface IGameLivingEntity extends IGameConfigurableEntity {

    double getDamage();

    double getSpeed();
    double getMaxHealth();

    // TODO use GameEffectParameters's probability property
    void applyEffect(GameEffectParameters effectParameters);
    void applyEffect(GameEffect effect, int durationTicks);
    void updateEffects();
    boolean hasEffect(String effectID);

    long getEffectStartTime(String effectId);

    int getEffectIterations(String effectId);

    long getEffectDurationMillis(String effectId);

    int getEffectDurationTicks(String effectId);

    long getEffectElapsedMillis(String effectId);

    int getEffectElapsedTicks(String effectId);

    long getEffectRemainingMillis(String effectId);

    int getEffectRemainingTicks(String effectId);

    void removeEffect(String effectId);
    void removeEffect(GameEffect effect);
    List<String> getEffectIds();
    List<GameEffect> getEffects();

    void initHPBar();

    ArrayList<Armor> getArmors();

    double getHealth();
    double getKnockback();

    boolean isShowHP();

    LivingEntity getLivingEntity();
    ILootTableContainer getLootTableManager();

    void setBaseSpeed();
    void setSpeed(double speed);
    void setHealth(double health);
    void setMaxHealth(double maxHealth);
    void setDamage(double damage);
    void setShowHP(boolean showHP);

    boolean getShowHP();

    void addHealth(double health);

    void subHealth(double health);

    boolean kill(@Nullable IGamePlayer gamePlayer, DamageReason reason);

    void damage(@Nullable Entity attacker, double amount, DamageReason reason);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, boolean isBonusDamage);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon);
    void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage);
    //void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon, boolean isBonusDamage);

    HashSet<Element> getTotalElements();
    ArrayList<Element> getElements();
    boolean hasElement(Element element);
    boolean hasElement(String elementName);


    void forAllTotalElements(Consumer<Element> consumer);

    void knockback(@Nullable Entity attacker, double multiplier);


    ExtraDamageInfo computeExtraDamage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation);

    boolean isDamageInteractionLegal(@Nullable Entity attacker, @Nullable Location hitLocation);
    boolean isDamageInteractionLegal(@Nullable Entity attacker);

    void updateName();

    boolean checkHeadshot(Location hitLocation);

    boolean isKillOnPassengerDeath();

    void applyRandomArmorRevengeEffects(IGameLivingEntity victim);
}
