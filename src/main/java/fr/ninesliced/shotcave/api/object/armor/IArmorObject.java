package fr.ninesliced.shotcave.api.object.armor;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.armor.ArmorSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.UUID;

public interface IArmorObject extends IModularObject, IArmorStat {
    UUID getObjectId();
    IArmor getArmor();
    ItemStack getItem();
    IArmorSet getArmorSet();
    ArmorSlot getSlot();

    void setDefense(double defense);
    void setDefenseToughness(double defenseToughness);
    void setBulletDamage(double bulletDamage);
    void setSummonLifeDuration(double summonLifeDuration);
    void setMeleeDamage(double meleeDamage);
    void setCooldownReduction(double cooldownReduction);
    void setAttackSpeed(double attackSpeed);
    void setMaxHealth(double maxHealth);
    void setSpeed(double speed);
    void setReviveReduction(double reviveReduction);
    void setFaintBonusMillis(double faintBonusMillis);
    void setEffectDurationBonus(double effectDurationBonus);
    void setLuck(int luck);
}
