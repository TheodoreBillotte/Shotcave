package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.*;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Predicate;

public abstract class Weapon extends ModuleContainer implements IWeapon {
    public static final int DEFAULT_MELEE_COOLDOWN = 10;
    public static final double LOW_AMMO_PERCENTAGE = 0.222222222; // equals 4/18
    private final ConfigurationSection configSection;
    private PropertyWrapper properties;
    public ItemLore itemLore;
    private String category;
    private String id;
    private String name; // This doesn't seem to be used, remove?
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


    private ArrayList<String> lore;
    private ArrayList<Element> elements;
    private ArrayList<GameEffectParameters> effects;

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

        this.name = Text.get("weapon." + section.getName() + ".name"); // Doesn't seem to be used, remove?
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

        this.elements = ChemistryManager.getInstance().getElements(section.getStringList("elements"));
        this.effects = ChemistryManager.getInstance().buildEffectParameterList(section.getConfigurationSection("effects"));
        this.properties = new PropertyWrapper(section.getConfigurationSection("properties"));

        this.itemLore = new ItemLore();
    }

    public static double getLowAmmoPercentage() {
        return LOW_AMMO_PERCENTAGE;
    }

    @Override
    public IWeaponObject build(IGame game) {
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
            game.addWeapon(weaponObject);
        }

        return weaponObject;
    }

    protected IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack) {
        return new WeaponObject(game, this, itemStack);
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
        for (GameEffectParameters effectParams: this.effects) {
            GameEffect effect = effectParams.effect();
            itemLore.add(effect.getLoreText(effectParams), 7);
        }
    }

    @Override
    public void onMeleeAttack(@NotNull IGameEntity damager, @Nullable IGameLivingEntity victim, double damage) {
        Entity livingEntity = damager.getEntity();

        if (damager instanceof IGamePlayer playerDamager) {
            Player player = playerDamager.getPlayer();
            if (player == null)
                return;

            ItemStack itemStack = player.getInventory().getItemInMainHand();
            if (player.getCooldown(itemStack.getType()) > 0)
                return;

            double attackSpeed = ArmorManager.getInstance().getAttackSpeedIncrease(playerDamager);
            player.setCooldown(itemStack.getType(), (int) Math.max(getMeleeCooldown() * (1 - attackSpeed / 100), 0));
        }

        Location damageLocation = GameUtil.raytraceDamageLocation(damager, victim);
        DamageReason damageReason = this.getMeleeDamageReason();

        damage = this.computeExtraDamage(damager);

//        ExtraDamageInfo damageInfo = victimGameLivEnt.computeExtraDamage(damager, damage, damageReason, damageLocation);
//        damage = damageInfo.amount();

        if (victim == null)
            return;

        victim.damage(damager, damage, damageReason, damageLocation, this);//, damageInfo.isBonusDamage());
        this.onMeleeHit(damager, victim, null);
    }

    protected DamageReason getMeleeDamageReason() {
        return DamageReason.MELEE_WEAK;
    }

    @Override
    public PropertyWrapper getProperties() {
        return properties;
    }

    public Predicate<Entity> getHitCondition(IGameEntity attacker) {
        return (victim) -> {
            if (victim == attacker.getEntity())
                return false;

            if (victim instanceof Player p) {
                IGamePlayer player = GameManager.getInstance().getGamePlayer(p);
                if (player == null)
                    return false;
                return !(attacker instanceof IGamePlayer) && player.isAlive();
            }

            if (victim instanceof Projectile)
                return true;

            IGameLivingEntity livingVictim = GameManager.getInstance().getGameLivingEntity(victim);
            if (livingVictim == null)
                return false;

            return livingVictim.isDamageInteractionLegal(attacker);
        };
    }

    public double computeExtraDamage(IGameEntity attacker) {
        // Armor boost
        double armorDamageBoost = attacker instanceof IGameLivingEntity living ? getArmorDamageBoost(living): 1;
        return getDamage() * armorDamageBoost;
    }

    public void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        double damageVal = this.computeExtraDamage(damager);
        victim.damage(damager, damageVal, DamageReason.RAYCAST, hitLocation, this);

        this.onHit(damager, victim, hitLocation);
    };

    public void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {

    }

    public void onMeleeHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {

    }

    protected void applyEffectsToVictim(IGameEntity damager, IGameLivingEntity victim) {
        if (victim == null)
            return;

        double durationBonus = damager instanceof IGameLivingEntity living ? ArmorManager.getInstance().getEffectDurationBonus(living) : 1;
        for (GameEffectParameters effectParam: this.effects) {
            double duration = effectParam.durationTicks() * durationBonus;
            victim.applyEffect(effectParam, (int) duration);
        }
    }

    protected double getArmorDamageBoost(IGameLivingEntity shooter) {
        // Should be overridden in child classes
        return 1;
    }

    protected void applyElementInteractions(IGameEntity attacker, IGameLivingEntity victim) {
        if (victim == null) return;

        victim.forAllTotalElements((victimElement) -> {
            for (Element myElement : this.getElements()) {
                ChemistryManager.getInstance().applyReaction(victim, victimElement, myElement);
            }
        });
    }

    public String getName() {
        return name;
    }

    public ArrayList<String> getLore() {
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

    public ArrayList<Element> getElements() {
        return elements;
    }

    public ArrayList<GameEffectParameters> getEffects() {
        return effects;
    }

    public double getKnockback() {
        return knockback;
    }

    public ConfigurationSection getSection() {
        return this.configSection;
    }
}