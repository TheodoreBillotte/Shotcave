package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import org.bukkit.inventory.ItemStack;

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
}
