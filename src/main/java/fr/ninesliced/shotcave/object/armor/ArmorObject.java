package fr.ninesliced.shotcave.object.armor;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.armor.IArmor;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.UUID;

public class ArmorObject extends GameObject implements IArmorObject {
    private final UUID uuid;
    private final IArmor armor;
    private final ItemStack item;

    private double defense;
    private double defenseToughness;
    private double bulletDamage;
    private double summonLifeDuration;
    private double meleeDamage;
    private double cooldownReduction;
    private double attackSpeed;
    private double maxHealth;
    private double speed;
    private double reviveReduction;
    private double faintBonusMillis;
    private double effectDurationBonus;
    private double thornsPercentage;

    private final ArrayList<GameEffectParameters> revengeEffects;
    private final ContextVariables contextVariables;

    public ArmorObject(IGame game, IArmor armor, ItemStack item) {
        super(game);
        this.uuid = UUID.randomUUID();
        this.armor = armor;
        this.item = item;
        this.defense = armor.getDefense();
        this.defenseToughness = armor.getDefenseToughness();
        this.bulletDamage = armor.getBulletDamage();
        this.summonLifeDuration = armor.getSummonLifeDuration();
        this.meleeDamage = armor.getMeleeDamage();
        this.cooldownReduction = armor.getCooldownReduction();
        this.attackSpeed = armor.getAttackSpeed();
        this.maxHealth = armor.getMaxHealth();
        this.speed = armor.getSpeed();
        this.reviveReduction = armor.getReviveReduction();
        this.faintBonusMillis = armor.getFaintBonusMillis();
        this.effectDurationBonus = armor.getEffectDurationBonus();
        this.thornsPercentage = armor.getThornsPercentage();
        this.revengeEffects = armor.getRevengeEffects();

        this.contextVariables = new ContextVariables();
        setVariables(contextVariables, "armor");
    }

    @Override
    public UUID getObjectId() {
        return uuid;
    }

    @Override
    public double getDefense() {
        return defense;
    }

    @Override
    public double getDefenseToughness() {
        return defenseToughness;
    }

    @Override
    public double getBulletDamage() {
        return bulletDamage;
    }

    @Override
    public double getSummonLifeDuration() {
        return summonLifeDuration;
    }

    @Override
    public double getMeleeDamage() {
        return meleeDamage;
    }

    @Override
    public double getCooldownReduction() {
        return cooldownReduction;
    }

    @Override
    public double getAttackSpeed() {
        return attackSpeed;
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public double getReviveReduction() {
        return reviveReduction;
    }

    @Override
    public ArrayList<GameEffectParameters> getRevengeEffects() {
        return revengeEffects;
    }

    @Override
    public ArmorSlot getSlot() {
        return armor.getSlot();
    }

    protected NamespacedKey getKey(String key) {
        return new NamespacedKey(Shotcave.instance, key);
    }

    @Override
    public void setDefense(double defense) {
        this.defense = defense;

        ItemStack itemStack = getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.ARMOR);
        meta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(
                getKey("defense"), this.getDefense(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ARMOR
        ));
    }

    @Override
    public void setDefenseToughness(double defenseToughness) {
        this.defenseToughness = defenseToughness;

        ItemStack itemStack = getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.ARMOR_TOUGHNESS);
        meta.addAttributeModifier(Attribute.ARMOR_TOUGHNESS, new AttributeModifier(
                getKey("defense_toughness"), this.getDefenseToughness(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ARMOR
        ));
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
        this.meleeDamage = meleeDamage;
    }

    @Override
    public void setCooldownReduction(double cooldownReduction) {
        this.cooldownReduction = cooldownReduction;
    }

    @Override
    public void setAttackSpeed(double attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    @Override
    public void setMaxHealth(double maxHealth) {
        this.maxHealth = maxHealth;

        ItemStack itemStack = getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.MAX_HEALTH);
        meta.addAttributeModifier(Attribute.MAX_HEALTH, new AttributeModifier(
                getKey("max_health"), this.getMaxHealth(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ARMOR
        ));
    }

    @Override
    public void setSpeed(double speed) {
        this.speed = speed;

        ItemStack itemStack = getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.MOVEMENT_SPEED);
        meta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(
                getKey("speed"), this.getSpeed(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ARMOR
        ));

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

    @Override
    public void setThornsPercentage(double thornsPercentage) {
        this.thornsPercentage = thornsPercentage;
    }

    @Override
    public void addRevengeEffect(GameEffectParameters effect) {
        if (effect != null) {
            revengeEffects.add(effect);
        }
    }

    @Override
    public void removeRevengeEffect(GameEffectParameters effect) {
        if (effect != null) {
            revengeEffects.remove(effect);
        }
    }

    @Override
    public double getFaintBonusMillis() {
        return faintBonusMillis;
    }

    @Override
    public double getEffectDurationBonus() {
        return effectDurationBonus;
    }

    @Override
    public double getThornsPercentage() {
        return thornsPercentage;
    }

    public ItemStack getItem() {
        return item;
    }

    public IArmor getArmor() {
        return armor;
    }

    @Override
    public ContextVariables getContextVariables() {
        return contextVariables;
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
        contextVariables.setDouble(id + "_thorns_percentage", this::getThornsPercentage, this::setThornsPercentage);

        contextVariables.setString(id + "_name", getArmor().getName());
        contextVariables.setString(id + "_slot", getSlot().toString());
    }
}
