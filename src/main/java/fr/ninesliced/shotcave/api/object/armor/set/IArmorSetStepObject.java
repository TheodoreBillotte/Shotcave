package fr.ninesliced.shotcave.api.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.armor.IArmorStat;
import fr.ninesliced.shotcave.api.object.module.IModularObject;

public interface IArmorSetStepObject extends IModularObject, IArmorStat {
    IArmorSetStep getArmorSetStep();
    int getIndex();

    void addStep(IArmorObject armor);
    void removeStep(IArmorObject armor);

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
