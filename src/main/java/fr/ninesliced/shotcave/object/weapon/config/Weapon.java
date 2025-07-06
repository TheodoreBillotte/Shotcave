package fr.ninesliced.shotcave.object.weapon.config;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.tool.*;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;

public abstract class Weapon extends ModuleContainer implements IWeapon {
    public static final int DEFAULT_MELEE_COOLDOWN = 10;
    public static final double LOW_AMMO_PERCENTAGE = (double) 4 / 18;
    private final ConfigurationSection configSection;
    private List<String> customLore;
    private PropertyWrapper properties;
    public ItemLore itemLore;
    private String category;
    private String id;
    private String name;
    private String description;

    private double damage;
    private double knockback;
    private int cooldown;
    private double speed;
    private double attackSpeed;
    private double sneakSpeed;
    private double kbResistance; // entity and explosion
    private double scale;
    private double stepHeight;
    private double gravity;
    private double jumpStrength;
    private double burnTime;
    private double reach;


    private List<String> lore;
    private List<String> elements;
    private List<GameEffectParameter> effects;

    public Weapon(ConfigurationSection section) {
        this.configSection = section;

        ConfigurationSection itemSection = section.getConfigurationSection("item");
        if (itemSection == null) {
            String name = (section.getCurrentPath() == null) ? "[null]" : section.getCurrentPath();
            Shotcave.instance.getLogger().warning("WARNING: no item section found for '" +
                    name + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }

        this.id = section.getCurrentPath();

        this.name = Text.get("weapon." + section.getName() + ".name");
        this.description = Text.get("weapon." + section.getName() + ".description");
        if (!section.contains("category")) {
            LoggerUtil.warning("Weapon.<init>: no category provided for '" +
                    ((section.getCurrentPath() == null) ? "[null]" : section.getCurrentPath())
                    + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }
        this.category = section.getString("category");

        this.damage = section.getDouble("damage", 5);
        this.knockback = section.getDouble("knockback", 1);
        this.cooldown = section.getInt("cooldown", 1);
        this.speed = section.getDouble("speed", 0.0d);
        this.attackSpeed = section.getDouble("attack-speed", -1.0d);
        this.sneakSpeed = section.getDouble("sneak-speed", 0.0d);
        this.kbResistance = section.getDouble("knockback-resistance", 0.0d);
        this.scale = section.getDouble("scale", 0.0d);
        this.stepHeight = section.getDouble("step-height", 0.0d);
        this.gravity = section.getDouble("gravity", 0.00d);
        this.jumpStrength = section.getDouble("jump-strength", 0.0d);
        this.burnTime = section.getDouble("burn-time", 0.0d);
        this.reach = section.getDouble("reach", 0.0d);

        this.elements = section.getStringList("elements");
        this.effects = GameEffectParameter.buildList(section.getConfigurationSection("effects"));
        this.properties = new PropertyWrapper(section.getConfigurationSection("properties"));
        this.customLore = section.getStringList("lore");

        this.itemLore = new ItemLore();
    }

    public static double getLowAmmoPercentage() {
        return LOW_AMMO_PERCENTAGE;
    }

    @Override
    public IWeaponObject build(IGame game) {
        return build(game, false);
    }

    @Override
    public IWeaponObject build(IGame game, boolean hasToBeSaved) {
        ConfigurationSection itemSection = configSection.getConfigurationSection("item");

        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));

        itemBuilder.setName(this.name);
        itemBuilder.setUnbreakable(false);
        itemBuilder.setDamage(1);

        if (speed != 0)
            itemBuilder.setSpeed(speed * 0.2);

        if (attackSpeed != 0)
            itemBuilder.setAttackSpeed(attackSpeed);

        if (sneakSpeed != 0)
            itemBuilder.setSneakSpeed(sneakSpeed);

        if (kbResistance != 0)
            itemBuilder.setKnockbackResistance(kbResistance);

        if (scale != 0)
            itemBuilder.setScale(scale);

        if (stepHeight != 0)
            itemBuilder.setStepHeight(stepHeight);

        if (gravity != 0)
            itemBuilder.setGravity(gravity);

        if (jumpStrength != 0)
            itemBuilder.setJumpStrength(jumpStrength);

        if (burnTime != 0)
            itemBuilder.setBurnTime(burnTime);

        if (reach != 0)
            itemBuilder.setReach(reach);

        // FIXME: this is ugly but I can't find a better way to assign melee properties, change later if needed
        if (configSection.contains("category")) {
            String category = configSection.getString("category");
            if (category != null && category.equals("melee")) {
                if (this.getDamage() != 0)
                    itemBuilder.setDamage(this.getDamage()); // Uniquement pour armes melee

                if (this.getAttackSpeed() != 0)
                    itemBuilder.setAttackSpeed(this.getAttackSpeed());

                if (this.getKnockback() != 0)
                    itemBuilder.setKnockback(this.getKnockback());
            }
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        ItemStack itemStack = itemBuilder.getItem();

        this.initLore();
        itemLore.applyLore(itemStack);

        IWeaponObject weaponObject = getWeaponObjectInstance(game, itemStack);

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setString("type", "weapon");
        dataContainer.setString("weapon_id", weaponObject.getObjectId().toString());

        if (game != null) {
            dataContainer.setString("game", game.getName());

            if (hasToBeSaved)
                game.addWeapon(weaponObject);
        }

        return weaponObject;
    }

    public void initLore() {
        this.itemLore = new ItemLore();

        this.itemLore.add(this.description, 0);
        this.itemLore.add(" ", 0);

        // Bucket 1 is for ammo counters

        if (getDamage() != 0) {
            itemLore.add(Text.format("weapon.lore.damage", getDamage()), 2);
        }
        if (getCooldown() != 0) {
            itemLore.add(Text.format("weapon.lore.cooldown", ((double) getCooldown() / 20)), 5);
        }

        if (this.customLore != null && !this.customLore.isEmpty()) {
            itemLore.add(" ", 30);
            for (String loreLine : this.customLore) {
                itemLore.add(Text.format(loreLine), 30);
            }
        }

        if (!this.effects.isEmpty()) {
            itemLore.add(" ", 31);
            itemLore.add(Text.format("weapon.lore.effects", this.effects.size()), 31);
            for (GameEffectParameter effectParams : this.effects) {
                IGameEffect effect = effectParams.effect();
                itemLore.add(Text.format("weapon.lore.effect." + effectParams.effect().getId(), GameUtil.ticksToSeconds(effectParams.duration())), 31);
            }
        }
    }

    public DamageReason getMeleeDamageReason() {
        return DamageReason.MELEE_WEAK;
    }

    @Override
    public PropertyWrapper getProperties() {
        return properties;
    }

    public double getArmorDamageBoost(IGameLivingEntity shooter) {
        // Should be overridden in child classes
        return 1;
    }

    public String getName() {
        return name;
    }

    public List<String> getLore() {
        return lore;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    public double getSpeed() {
        return speed;
    }

    public String getId() {
        return id;
    }

    public double getDamage() {
        return damage;
    }

    public ConfigurationSection getConfigSection() {
        return configSection;
    }

    public int getCooldown() {
        return cooldown;
    }

    public int getMeleeCooldown() {
        return DEFAULT_MELEE_COOLDOWN;
    }

    public String getDescription() {
        return description;
    }

    public ItemLore getItemLore() {
        return itemLore;
    }

    public String getCategory() {
        return category;
    }

    public List<String> getElements() {
        return elements;
    }

    public List<GameEffectParameter> getEffects() {
        return effects;
    }

    public double getKnockback() {
        return knockback;
    }

    public ConfigurationSection getSection() {
        return this.configSection;
    }
}