package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.UUID;

public interface IWeaponObject extends IModularObject {
    UUID getObjectId();
    IWeapon getWeapon();
    ItemStack getItem();

    IGame getGame();
    double getKnockback();
    double getAttackSpeed();
    double getSpeed();
    double getDamage();
    int getCooldown();

    ArrayList<Element> getElements();
    ArrayList<GameEffectParameters> getEffects();

    void setAttackSpeed(double attackSpeed);
    void setKnockback(double knockback);
    void setSpeed(double speed);
    void setDamage(double damage);
    void setCooldown(int cooldown);

    void addElement(Element element);
    void addEffect(GameEffectParameters effect);

    void removeElement(Element element);
    void removeEffect(GameEffectParameters effect);

    void onMeleeAttack(@NotNull IGameEntity attacker, @Nullable IGameLivingEntity victim, double damage);
    double computeExtraDamage(IGameEntity attacker);
    void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation);
    void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation);
}
