package fr.ninesliced.shotcave.api.object.entity;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.object.ExtraDamageInfo;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.game.chemistry.effect.GameEffectInstance;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import org.bukkit.Location;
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

    // Effects
    void applyEffect(GameEffectParameters effectParameters, int durationTicks);
    void applyEffect(GameEffectParameters effectParameters);
    void updateEffects();
    boolean hasEffect(GameEffect effect);

    GameEffectInstance getEffect(GameEffect effect);

    GameEffectInstance getEffect(String effectId);

    boolean removeEffect(String effectId);
    boolean removeEffect(GameEffect effect);
    List<String> getEffectIds();
    ArrayList<GameEffectInstance> getEffects();

    void initHPBar();

    List<IArmorObject> getArmors();

    double getHealth();
    double getKnockback();
    double getKnockbackResistance();
    double getScale();
    double getStepHeight();
    double getGravity();
    double getJumpStrength();
    double getBurningTime();

    boolean isShowHealth();

    LivingEntity getLivingEntity();
    ILootTableContainer getLootTableManager();

    void setBaseSpeed();
    void setSpeed(double speed);
    void setHealth(double health);
    void setMaxHealth(double maxHealth);
    void setDamage(double damage);
    void setShowHealth(boolean showHealth);
    void setAlive(boolean alive);
    void setElements(ArrayList<Element> elements);
    void setKnockback(double knockback);
    void setKnockbackResistance(double knockbackResistance);
    void setScale(double scale);
    void setStepHeight(double stepHeight);
    void setGravity(double gravity);
    void setJumpStrength(double jumpStrength);
    void setBurningTime(double burnTime);
    void setLootTable(LootTableContainer lootTable);
    void setRange(double range);

    void addHealth(double health);

    void subHealth(double health);

    boolean kill(@Nullable IGamePlayer gamePlayer, DamageReason reason);

    void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason);
    void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, boolean isBonusDamage);
    void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation);
    void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, IWeaponObject weapon);
    void damage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage);
    //void damage(@Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, IWeapon weapon, boolean isBonusDamage);

    HashSet<Element> getTotalElements();
    ArrayList<Element> getElements();
    boolean hasElement(Element element);
    boolean hasElement(String elementName);


    void forAllTotalElements(Consumer<Element> consumer);

    void knockback(@Nullable IGameEntity attacker, double multiplier);


    ExtraDamageInfo computeExtraDamage(@Nullable IGameEntity attacker, double amount, DamageReason reason, Location damageLocation);

    boolean isDamageInteractionLegal(@Nullable IGameEntity attacker, @Nullable Location hitLocation);
    boolean isDamageInteractionLegal(@Nullable IGameEntity attacker);

    void updateName();

    boolean checkHeadshot(Location hitLocation);

    boolean isKillOnPassengerDeath();
}
