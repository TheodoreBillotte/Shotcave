package fr.ninesliced.shotcave.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStep;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.tool.GameUtil;
import org.bukkit.configuration.ConfigurationSection;

public class ArmorSetStep extends ModuleContainer implements IArmorSetStep {
    private final ConfigurationSection section;
    private final PropertyWrapper propertyWrapper;
    private final IArmorSet armorSet;
    private final boolean valid;
    private final int index;

    private final double speed;
    private final double defense;
    private final double defenseToughness;
    private final double maxHealth;
    private final double bulletDamage;
    private final double meleeDamage;
    private final double cooldownReduction;
    private final double attackSpeed;
    private final double summonLifeDuration;
    private final double reviveReduction;
    private final double faintBonusMillis;
    private final double effectDurationBonus;
    private final int luck;

    public ArmorSetStep(ConfigurationSection section, IArmorSet armorSet, int index) {
        this.armorSet = armorSet;
        this.section = section;
        this.index = index;

        if (section == null) {
            this.valid = false;
            this.speed = 0;
            this.defense = 0;
            this.defenseToughness = 0;
            this.maxHealth = 0;
            this.bulletDamage = 0;
            this.meleeDamage = 0;
            this.cooldownReduction = 0;
            this.attackSpeed = 0;
            this.summonLifeDuration = 0;
            this.reviveReduction = 0;
            this.faintBonusMillis = 0;
            this.effectDurationBonus = 0;
            this.luck = 0;
            this.propertyWrapper = new PropertyWrapper();
            return;
        }

        this.valid = true;
        this.propertyWrapper = new PropertyWrapper(section.getConfigurationSection("properties"));
        this.defense = section.getDouble("defense", 0);
        this.defenseToughness = section.getDouble("defense-toughness", 0);
        this.speed = section.getDouble("speed", 0);
        this.maxHealth = section.getDouble("max-health", 0);

        this.bulletDamage = section.getDouble("bullet-damage", 0) / 100;
        this.meleeDamage = section.getDouble("melee-damage", 0) / 100;
        this.cooldownReduction = section.getDouble("cooldown-reduction", 0);
        this.attackSpeed = section.getDouble("attack-speed", 0);
        this.summonLifeDuration = section.getDouble("summon-life-duration", 0);
        this.reviveReduction = section.getDouble("revive-reduction", 0.0);
        this.faintBonusMillis = GameUtil.ticksToMillis(section.getInt("faint-time-bonus", 0));
        this.effectDurationBonus = section.getDouble("effect-duration-bonus", 0.0) / 100.0;
        this.luck = section.getInt("luck", 0);
    }

    @Override
    public PropertyWrapper getPropertyWrapper() {
        return this.propertyWrapper;
    }

    @Override
    public IArmorSet getArmorSet() {
        return this.armorSet;
    }

    @Override
    public int getIndex() {
        return this.index;
    }

    @Override
    public double getDefense() {
        return this.defense;
    }

    @Override
    public double getDefenseToughness() {
        return this.defenseToughness;
    }

    @Override
    public double getBulletDamage() {
        return this.bulletDamage;
    }

    @Override
    public double getSummonLifeDuration() {
        return this.summonLifeDuration;
    }

    @Override
    public double getMeleeDamage() {
        return this.meleeDamage;
    }

    @Override
    public double getCooldownReduction() {
        return this.cooldownReduction;
    }

    @Override
    public double getAttackSpeed() {
        return this.attackSpeed;
    }

    @Override
    public double getMaxHealth() {
        return this.maxHealth;
    }

    @Override
    public double getSpeed() {
        return this.speed;
    }

    @Override
    public double getReviveReduction() {
        return this.reviveReduction;
    }

    @Override
    public double getFaintBonusMillis() {
        return this.faintBonusMillis;
    }

    @Override
    public double getEffectDurationBonus() {
        return this.effectDurationBonus;
    }

    @Override
    public int getLuck() {
        return this.luck;
    }

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
