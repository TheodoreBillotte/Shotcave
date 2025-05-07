package fr.ninesliced.shotcave.object.armor.set;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStep;
import fr.ninesliced.shotcave.api.object.armor.set.IArmorSetStepObject;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;

public class ArmorSetStepObject extends GameObject implements IArmorSetStepObject {
    private final NamespacedKey attributesKey;

    private final ContextVariables contextVariables;
    private final IArmorSetStep armorSetStep;
    private final IGamePlayer player;
    private final int index;

    private double speed;
    private double defense;
    private double defenseToughness;
    private double maxHealth;
    private double bulletDamage;
    private double meleeDamage;
    private double cooldownReduction;
    private double attackSpeed;
    private double summonLifeDuration;
    private double reviveReduction;
    private double faintBonusMillis;
    private double effectDurationBonus;

    public ArmorSetStepObject(IGamePlayer player, IArmorSetStep armorSetStep) {
        super(player.getGame());
        this.index = armorSetStep.getIndex();
        this.armorSetStep = armorSetStep;
        this.player = player;

        this.attributesKey = new NamespacedKey(Shotcave.instance, "armor_set_" + armorSetStep.getArmorSet().getId());

        this.setDefense(armorSetStep.getDefense());
        this.setDefenseToughness(armorSetStep.getDefenseToughness());
        this.setMaxHealth(armorSetStep.getMaxHealth());
        this.setSpeed(armorSetStep.getSpeed());
        this.setBulletDamage(armorSetStep.getBulletDamage());
        this.setMeleeDamage(armorSetStep.getMeleeDamage());
        this.setCooldownReduction(armorSetStep.getCooldownReduction());
        this.setAttackSpeed(armorSetStep.getAttackSpeed());
        this.setSummonLifeDuration(armorSetStep.getSummonLifeDuration());
        this.setReviveReduction(armorSetStep.getReviveReduction());
        this.setFaintBonusMillis(armorSetStep.getFaintBonusMillis());
        this.setEffectDurationBonus(armorSetStep.getEffectDurationBonus());

        this.contextVariables = new ContextVariables();
        setVariables(contextVariables, "armor_set");
    }

    @Override
    public ContextVariables getContextVariables() {
        return this.contextVariables;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setDouble(id + "_defense", this::getDefense, this::setDefense);
        contextVariables.setDouble(id + "_defense_toughness", this::getDefenseToughness, this::setDefenseToughness);
        contextVariables.setDouble(id + "_bullet_damage", this::getBulletDamage, this::setBulletDamage);
        contextVariables.setDouble(id + "_summon_life_duration", this::getSummonLifeDuration, this::setSummonLifeDuration);
        contextVariables.setDouble(id + "_melee_damage", this::getMeleeDamage, this::setMeleeDamage);
        contextVariables.setDouble(id + "_cooldown_reduction", this::getCooldownReduction, this::setCooldownReduction);
        contextVariables.setDouble(id + "_attack_speed", this::getAttackSpeed, this::setAttackSpeed);
        contextVariables.setDouble(id + "_max_health", this::getMaxHealth, this::setMaxHealth);
        contextVariables.setDouble(id + "_speed", this::getSpeed, this::setSpeed);
        contextVariables.setDouble(id + "_revive_reduction", this::getReviveReduction, this::setReviveReduction);
        contextVariables.setDouble(id + "_faint_bonus_millis", this::getFaintBonusMillis, this::setFaintBonusMillis);
        contextVariables.setDouble(id + "_effect_duration_bonus", this::getEffectDurationBonus, this::setEffectDurationBonus);
    }

    @Override
    public IArmorSetStep getArmorSetStep() {
        return this.armorSetStep;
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
    public void setDefense(double defense) {
        setAttributeModifier(Attribute.ARMOR, defense);
        this.defense = defense;
    }

    @Override
    public void setDefenseToughness(double defenseToughness) {
        setAttributeModifier(Attribute.ARMOR_TOUGHNESS, meleeDamage);
        this.defenseToughness = defenseToughness;
    }

    @Override
    public void setBulletDamage(double bulletDamage) {
        this.bulletDamage = bulletDamage;
    }

    @Override
    public void setSummonLifeDuration(double summonLifeDuration) {
        this.summonLifeDuration = summonLifeDuration;
    }

    @Override
    public void setMeleeDamage(double meleeDamage) {
        setAttributeModifier(Attribute.ATTACK_DAMAGE, meleeDamage);
        this.meleeDamage = meleeDamage;
    }

    @Override
    public void setCooldownReduction(double cooldownReduction) {
        setAttributeModifier(Attribute.ATTACK_SPEED, cooldownReduction);
        this.cooldownReduction = cooldownReduction;
    }

    @Override
    public void setAttackSpeed(double attackSpeed) {
        setAttributeModifier(Attribute.ATTACK_SPEED, attackSpeed);
        this.attackSpeed = attackSpeed;
    }

    @Override
    public void setMaxHealth(double maxHealth) {
        setAttributeModifier(Attribute.MAX_HEALTH, maxHealth);
        this.maxHealth = maxHealth;
    }

    @Override
    public void setSpeed(double speed) {
        setAttributeModifier(Attribute.MOVEMENT_SPEED, speed);
        this.speed = speed;
    }

    @Override
    public void setReviveReduction(double reviveReduction) {
        this.reviveReduction = reviveReduction;
    }

    @Override
    public void setFaintBonusMillis(double faintBonusMillis) {
        this.faintBonusMillis = faintBonusMillis;
    }

    @Override
    public void setEffectDurationBonus(double effectDurationBonus) {
        this.effectDurationBonus = effectDurationBonus;
    }

    private void setAttributeModifier(Attribute attribute, double value) {
        Player player = this.player.getPlayer();
        if (player == null)
            return;

        AttributeInstance attributeInstance = player.getAttribute(attribute);
        if (attributeInstance == null)
            return;

        attributeInstance.getModifiers().stream()
                .filter(mod -> mod.getKey().equals(attributesKey)).findAny()
                .ifPresent(attributeInstance::removeModifier);

        attributeInstance.addModifier(new AttributeModifier(attributesKey, value, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
    }
}
