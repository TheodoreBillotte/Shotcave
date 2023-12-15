package fr.theobosse.shotcave.object.weapon;

import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.api.chemistry.Element;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.object.collectible.CollectibleItem;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.ItemBuilder;
import fr.theobosse.shotcave.tool.ItemLore;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.swing.plaf.metal.MetalTheme;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Predicate;

public abstract class Weapon implements IWeapon {
    public static final int DEFAULT_MELEE_COOLDOWN = 10;
    public static final double LOW_AMMO_PERCENTAGE = 0.222222222; // equals 4/18
    private final ConfigurationSection configSection;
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

        this.elements = ChemistryManager.getElementsStatic(section.getStringList("elements"));
        this.effects = ChemistryManager.buildEffectParameterList(section.getConfigurationSection("effects"));

        this.itemLore = new ItemLore();
    }

    public static double getLowAmmoPercentage() {
        return LOW_AMMO_PERCENTAGE;
    }

    public ItemStack build() {
        ConfigurationSection itemSection = configSection.getConfigurationSection("item");

        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));

        itemBuilder.setName(this.name);
        itemBuilder.setUnbreakable(false);
        itemBuilder.setDamage(1);

        if (speed != 0)
            itemBuilder.setSpeed(speed * 0.2);

        // FIXME: this is ugly but I can't find a better way to assign melee properties, change later if needed
        if (configSection.contains("category")) {
            String category = configSection.getString("category");
            if (category != null && category.equals("melee")) {
                if (this.getDamage() != 0)
                    itemBuilder.setDamage(this.getDamage()); // Uniquement pour armes melee

                if (this.getAttackSpeed() != 0)
                    itemBuilder.setAttackSpeed(this.getAttackSpeed());
            }
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        ItemStack itemStack = itemBuilder.getItem();

        this.initLore();
        itemLore.applyLore(itemStack);

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setString("type", "weapon");
        dataContainer.setString("id", id);

        return itemStack;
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
    public void onMeleeAttack(@NotNull Player damager, @Nullable Damageable victim, double damage) {
        ItemStack itemStack = damager.getInventory().getItemInMainHand();
        if (damager.getCooldown(itemStack.getType()) > 0) {
            return;
        }

        damager.setCooldown(itemStack.getType(), (int) Math.max(getMeleeCooldown() * (1 - ArmorManager.getAttackSpeedIncrease(damager) / 100), 0));

        Location damageLocation = GameUtil.raytraceDamageLocation(damager, victim);
        DamageReason damageReason = this.getMeleeDamageReason();

        damage = this.computeExtraDamage(damager);

        IGameLivingEntity victimGameLivEnt = EntityManager.getGameLivingEntityStatic(victim);
        if (victimGameLivEnt == null)
            return;
//        ExtraDamageInfo damageInfo = victimGameLivEnt.computeExtraDamage(damager, damage, damageReason, damageLocation);
//        damage = damageInfo.amount();

        victimGameLivEnt.damage(damager, damage, damageReason, damageLocation, this);//, damageInfo.isBonusDamage());

        this.onMeleeHit(damager, victim, null);
    }

    protected DamageReason getMeleeDamageReason() {
        return DamageReason.MELEE_WEAK;
    }

    public Predicate<Entity> getHitCondition(LivingEntity attacker) {
        return (victim) -> {
            if (victim == attacker)
                return false;

            if (victim instanceof Player)
                return !(attacker instanceof Player);

            if (victim instanceof Projectile)
                return true;

            IGameLivingEntity livingVictim = EntityManager.getGameLivingEntityStatic(victim);
            if (livingVictim == null)
                return false;

            return livingVictim.isDamageInteractionLegal(attacker);
        };
    }

    public double computeExtraDamage(LivingEntity attacker) {
        // Armor boost
        double armorDamageBoost = getArmorDamageBoost(attacker);
        return getDamage() * armorDamageBoost;
    }

    public void hit(LivingEntity damager, Damageable victim, Location hitLocation) {
        IGameEntity gameEntity = EntityManager.getGameEntityStatic(victim);
        if (!(gameEntity instanceof IGameLivingEntity gameLivingEntity))
            return;

        double damageVal = this.computeExtraDamage(damager);
        gameLivingEntity.damage(damager, damageVal, DamageReason.RAYCAST, hitLocation, this);

        this.onHit(damager, victim, hitLocation);
    };

    public void onHit(LivingEntity damager, Damageable victim, Location hitLocation) {

    }
    public void onMeleeHit(LivingEntity damager, Damageable victim, Location hitLocation) {

    }

    protected void applyEffectsToVictim(IGameLivingEntity damager, IGameLivingEntity victim) {
        for (GameEffectParameters effectParam: this.effects) {
            double duration = effectParam.durationTicks() * ArmorManager.getEffectDurationBonus(damager.getLivingEntity());
            victim.applyEffect(effectParam.effect(), (int) duration);
        }
    }

    protected double getArmorDamageBoost(LivingEntity shooter) {
        // Should be overridden in child classes
        return 1;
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
}