package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.projectile_gun.PotatoCannon;
import fr.theobosse.roguelike.objects.weapons.projectile_gun.ProjectileGun;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.InstrumentWeapon;
import fr.theobosse.roguelike.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.roguelike.objects.weapons.summoner_gun.DynamiteWeapon;
import fr.theobosse.roguelike.objects.weapons.summoner_gun.SummonerGun;
import fr.theobosse.roguelike.tools.*;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public abstract class Weapon {
    public static final int DEFAULT_MELEE_COOLDOWN = 10;
    public static final double HEADSHOT_MULTIPLIER = 1.5;
    public static double LOW_AMMO_PERCENTAGE = 0.222222222; // equals 4/18
    public static final HashMap<String, Weapon> weapons = new HashMap<>();
    private final ConfigurationSection configSection;
    public ItemLore itemLore;
    private String category;
    private String id;
    private String name; // This doesn't seem to be used, remove?
    private String description;
    private double damage;
    private int cooldown;
    private double speed;
    private double attackSpeed;
    private ArrayList<String> lore;
    private boolean isFire;
    private int fireLen;
    private boolean isIce;
    private int iceLen;
    private boolean isPetrol;
    private int petrolLen;

    public Weapon(ConfigurationSection section) {
        this.configSection = section;

        ConfigurationSection itemSection = section.getConfigurationSection("item");
        if (itemSection == null) {
            String name = (section.getCurrentPath() == null) ? "[NULL]" : section.getCurrentPath();
            RogueLike.instance.getLogger().warning("WARNING: no item section found for '" +
                    name + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }

        this.id = section.getCurrentPath();

        this.name = Text.get("weapon." + section.getName() + ".name"); // Doesn't seem to be used, remove?
        this.description = Text.get("weapon." + section.getName() + ".description");
        if (!section.contains("category")) {
            DebugUtil.warning("Weapon.<init>: no category provided for '" +
                    ((section.getCurrentPath() == null) ? "[NULL]" : section.getCurrentPath())
                    + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }
        this.category = section.getString("category");

        this.damage = section.getDouble("damage", 5);
        this.cooldown = section.getInt("cooldown", 1);
        this.speed = section.getDouble("speed", 0.0d);
        this.attackSpeed = section.getDouble("attack-speed", -1.0d);

        // Effects
        this.isFire = section.getBoolean("is-fire", false);
        this.fireLen = section.getInt("fire-len", 1);
        this.isIce = section.getBoolean("is-ice", false);
        this.iceLen = section.getInt("ice-len", 1);
        this.isPetrol = section.getBoolean("is-petrol", false);
        this.petrolLen = section.getInt("petrol-len", 1);

        this.itemLore = new ItemLore();
    }

    @Nullable
    public static Weapon getWeapon(String id) {
        if (id == null) {
            DebugUtil.warning("Weapon.getWeapon: attempt to get weapon with id null, returning null");
            return null;
        }
        if (!weapons.containsKey(id)) {
            DebugUtil.warning("Weapon.getWeapon: cannot find weapon with id '" + id + "', returning null");
            return null;
        }

        return weapons.get(id);
    }

    @Nullable
    public static Weapon getWeapon(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getWeapon(entity.getEquipment().getItemInMainHand());
    }

    @Nullable
    public static Weapon getWeapon(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        if (!Weapon.isWeapon(itemStack)) {
            return null;
        }
        DataManager dataManager = new DataManager(itemStack);
        String id = dataManager.getString("id");
        if (id == null) {
            return null;
        }
        return getWeapon(id);
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("weapons");
        if (config == null) {
            DebugUtil.warning("Weapon.load: no weapons.yml file found. Aborting loading of weapons.");
            return;
        }
        weapons.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            Weapon weapon;
            if (configSection == null)
                continue;

            String categoryString = configSection.getString("category", "");
            weapon = switch (categoryString) {
                case "raycast" -> new RaycastGun(configSection);
                case "projectile" -> new ProjectileGun(configSection);
                case "summoner" -> new SummonerGun(configSection);
                case "melee" -> new MeleeWeapon(configSection);
                case "dynamite" -> new DynamiteWeapon(configSection);
                case "instrument" -> new InstrumentWeapon(configSection);
                case "potato-cannon" -> new PotatoCannon(configSection);
                default -> {
                    DebugUtil.warning("Weapon.load: invalid category provided for '" + id + "' weapon: '" + categoryString + "'");
                    yield new MeleeWeapon(configSection);
                }
            };
            weapons.put(id, weapon);
        }
    }

    public static boolean isWeapon(ItemStack itemStack) {
        DataManager dataManager = new DataManager(itemStack);
        if (!dataManager.containsString("type"))
            return false;
        return dataManager.getString("type").equals("weapon");
    }

    @Nullable
    public static DataManager getWeaponData(LivingEntity shooter) {
        ItemStack itemStack = shooter.getEquipment().getItemInMainHand();
        return getWeaponData(itemStack);
    }

    @Nullable
    public static DataManager getWeaponData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeapon(itemStack))
            return null;
        return new DataManager(itemStack);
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
        if (speed != 0) {
            itemBuilder.setSpeed(speed * 0.2);
        }

        // FIXME: this is ugly but I can't find a better way to assign melee properties, change later if needed
        if (configSection.contains("category")) {
            String categ = configSection.getString("category");
            if (categ != null && categ.equals("melee")) {
                if (this.getDamage() != 0) {
                    itemBuilder.setDamage(this.getDamage()); // Uniquement pour armes melee
                }
                if (this.getAttackSpeed() != 0) {
                    //itemBuilder.getLore().add("§6\uD83D\uDDE1 Attack speed : §a" + this.getAttackSpeed());
                    itemBuilder.setAttackSpeed(this.getAttackSpeed());
                }
            }
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        ItemStack itemStack = itemBuilder.getItem();

        this.initLore();
        itemLore.applyLore(itemStack);

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setString("type", "weapon");
        dataManager.setString("id", id);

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
        if (isFire()) {
            itemLore.add(Text.format("weapon.lore.fire-duration", (double) getFireLen() / 20), 7);
        }
        if (isIce()) {
            itemLore.add(Text.format("weapon.lore.freeze-duration", (double) getIceLen() / 20), 7);
        }
    }

    public void onMeleeAttack(Player player, Entity attacked) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();

        if (player.getCooldown(itemStack.getType()) > 0) {
            return;
        }
        player.setCooldown(itemStack.getType(), Weapon.DEFAULT_MELEE_COOLDOWN);
    }

    public void applyEffects(Enemy enemy, Entity victim) {
        if (this.isFire()) {
            victim.setFireTicks(getFireLen());
        }
        if (this.isIce()) {
            enemy.applyIceEffect(victim, this);
        }
        if (this.isPetrol()) {
            enemy.applyPetrolEffect(victim, this);
        }
    }

    public Predicate<Entity> getHitCondition(Entity attacker) {
//        (e instanceof Damageable) && (new DataManager(e)).get("type", PersistentDataType.STRING) != null
        Predicate<Entity> predicate = (victim) -> victim != attacker && Enemy.isDamageInteractionLegal(attacker, victim);
        return predicate;
    }

    public double computeExtraDamage(LivingEntity attacker, Damageable victim, Location hitLocation) {
        // Armor boost
        double armorDamageBoost = getArmorDamageBoost(attacker);
        double damageVal = getDamage() * (1 + (armorDamageBoost / 100));

        // Headshot
        Enemy victimEnemy = Enemy.getEnemy(victim);
        if (victimEnemy != null && !victimEnemy.requiresHeadshot() && victimEnemy.checkHeadshot(victim, hitLocation)) {
            damageVal *= HEADSHOT_MULTIPLIER;
            victim.getWorld().spawnParticle(Particle.CRIT, hitLocation, 12, 0, 0, 0, 0.05);
        }

        return damageVal;
    }

    protected double getArmorDamageBoost(LivingEntity shooter) {
        return 0;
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

    public int getFireLen() {
        return fireLen;
    }

    public boolean isFire() {
        return isFire;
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

    public boolean isIce() {
        return isIce;
    }

    public int getIceLen() {
        return iceLen;
    }

    public boolean isPetrol() {
        return isPetrol;
    }

    public int getPetrolLen() {
        return petrolLen;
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
}