package fr.ninesliced.shotcave.api.object.armor;

public interface IArmorStat {
    double getDefense();
    double getDefenseToughness();
    double getBulletDamage();
    double getSummonLifeDuration();
    double getMeleeDamage();
    double getCooldownReduction();
    double getAttackSpeed();
    double getMaxHealth();
    double getSpeed();
    double getReviveReduction();
    double getFaintBonusMillis();
    double getEffectDurationBonus();
    int getLuck();
}
