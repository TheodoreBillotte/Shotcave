package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import javax.annotation.Nullable;
import javax.xml.crypto.Data;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class Weapon {

    public static final List<Weapon> weapons = new ArrayList<>();

    private final ConfigurationSection section;
    private final String id;
    private int maxAmmo;
    private String name;
    private String description;
    private int damage;
    private double speed;
    private double attackSpeed;
    private double range;
    private ArrayList<String> lore;

    // Projectiles
    private String projectile;
    private double projectileSpeed;
    private double cooldown;

    private boolean isFire;
    private int fireLen;

    public Weapon(ConfigurationSection section) {
        ConfigurationSection itemSection = section.getConfigurationSection("item");
        if (itemSection == null) {
            for (Player player: Bukkit.getOnlinePlayers()) {
                player.sendMessage("§cError: no item section found for '" +
                        ((section.getCurrentPath() == null) ? section.getCurrentPath() : "[NULL]")
                        + "' weapon."
                );
            }
            throw new NullPointerException("Item section is null");
        }
        ItemBuilder ib = new ItemBuilder(itemSection);

        this.section = section;
        this.id = section.getCurrentPath();

        this.name = ib.getName();
        this.description = section.getString("description");
        this.itemClass = section.getString("class");
        this.damage = section.getInt("damage");
        this.speed = section.getDouble("speed");
        this.attackSpeed = section.getDouble("attack-speed");
        this.maxAmmo = section.getInt("max-ammo");
        this.cooldown = section.getInt("cooldown");
        this.range = section.getDouble("range");

        // Fire
        this.isFire = section.getBoolean("is-fire", false);
        this.fireLen = section.getInt("fire-len", 1);

        // Projectiles
        this.projectile = section.getString("projectile");
        this.projectileSpeed = section.getDouble("projectile-speed");
    }

    public static Weapon getWeapon(String id) {
        for (Weapon wp : weapons)
            if (wp.id.equals(id))
                return wp;
        return null;
    }

    @Nullable
    public static Weapon getWeapon(Player player) {
        return getWeapon(player.getInventory().getItemInMainHand());
    }

    @Nullable
    public static Weapon getWeapon(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        DataManager dataManager = new DataManager(itemStack);
        if (! dataManager.get("type", PersistentDataType.STRING).equals("weapon")) {
            return null;
        }
        String id = dataManager.get("id", PersistentDataType.STRING);
        if (id == null) {
            return null;
        }
        return getWeapon(id);
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("weapons");
        for (String id : config.getKeys(false))
            weapons.add(new Weapon(Objects.requireNonNull(config.getConfigurationSection(id))));
    }

    public ItemStack build() {
        ConfigurationSection itemSection = section.getConfigurationSection("item");
        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));
        setName(itemBuilder.getName());
        itemBuilder.setName(itemBuilder.getName());
        itemBuilder.setUnbreakable(true);
        lore = new ArrayList<>();
        lore.add("§a");

        if (damage != 0) {
            lore.add("§c☠ Damage : §a" + damage);
            itemBuilder.setDamage(damage);
        } if (speed != 0) {
            lore.add("§b☄ Speed : §a" + speed);
            itemBuilder.setSpeed(speed * 0.2);
        } if (attackSpeed != 0) {
            lore.add("§6Attack speed : §a" + attackSpeed);
            itemBuilder.setAttackSpeed(attackSpeed);
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        itemBuilder.getLore().addAll(lore);
        ItemStack item = itemBuilder.getItem();

        ItemMeta im = item.getItemMeta();
        if (im == null) return null;
        PersistentDataContainer container = im.getPersistentDataContainer();
        container.set(new NamespacedKey(RogueLike.instance, "type"), PersistentDataType.STRING, "weapon");
        container.set(new NamespacedKey(RogueLike.instance, "id"), PersistentDataType.STRING, id);
        container.set(new NamespacedKey(RogueLike.instance, "ammo"), PersistentDataType.INTEGER, maxAmmo);
        item.setItemMeta(im);
        return item;
    }

    private static boolean isWeapon(ItemMeta itemMeta) {
        NamespacedKey key = new NamespacedKey(RogueLike.instance, "type");
        PersistentDataContainer data = itemMeta.getPersistentDataContainer();
        if (! data.getKeys().contains(key))
            return false;
        return data.get(key, PersistentDataType.STRING).equals("weapon");
    }

    @Nullable
    public static DataManager getWeaponData(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        return getWeaponData(itemStack);
    }

    @Nullable
    public static DataManager getWeaponData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeapon(itemMeta))
            return null;
        return new DataManager(itemStack);
    }

    public static boolean shoot(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        DataManager container = getWeaponData(player);
        if (container == null)
            return false;

        String id = container.getString("id");
        Weapon weapon = Weapon.getWeapon(id);
        DataManager weaponDataManager = Weapon.getWeaponData(player);

        // check for cooldown
        if (player.getCooldown(itemStack.getType()) > 0)
            return false;
        if (weapon == null)
            return false;
        if (weapon.getProjectile() == null)
            return false;
        if (weaponDataManager.get("ammo", PersistentDataType.INTEGER) <= 0) {
            return false;
        }

        // Create & spawn arrow
        //shootProjectile(player, weapon);
        shootRaycast(player, weapon, 0.1f);

        // Reset cooldown
        player.setCooldown(itemStack.getType(), (int) weapon.getCooldown());
        return true;
    }

    private static void shootProjectile(Player player, Weapon weapon) {
        double projSpeed = weapon.getProjectileSpeed();
        World world = player.getWorld();
        Location loc = player.getEyeLocation();
        Vector dirVec = player.getLocation().getDirection().normalize();

        Projectile p = (Projectile) world.spawnEntity(loc, EntityType.fromName(weapon.getProjectile()));
        p.setVelocity(dirVec.multiply(projSpeed));
    }

    private static void shootRaycast(Player player, Weapon weapon, double precision) {
        Location loc = player.getEyeLocation().clone();
        Vector dirVecUnit = player.getLocation().getDirection();
        Vector dirVec = dirVecUnit.multiply(precision);
        World world = player.getWorld();

        for (double m = 0.0f; m <= 10f; m += precision) {
            loc.add( dirVec );
            world.spawnParticle(Particle.REDSTONE, loc, 1, 0, 0, 0, 0.1,
                    new Particle.DustOptions(Color.GRAY, 0.5F));

            if (loc.getBlock().getType().isSolid()) {
                world.spawnParticle(Particle.REDSTONE, loc, 1, 0, 0, 0, 0.1,
                        new Particle.DustOptions(Color.GRAY, 0.8F));
                break;
            }
            Collection<Entity> collide = world.getNearbyEntities(loc, .2, .2, .2, (e) -> e instanceof Damageable && e != player);
            if (!collide.isEmpty()) {
                collide.forEach(e -> {
                    Damageable damageable = (Damageable) e;
                    damageable.damage(weapon.getDamage());
                    damageable.setVelocity(damageable.getVelocity().add( dirVecUnit.multiply(5) ));
                });
                break;
            }
        }
    }
    
    public String getDescription() {
        return description;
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

    public int getMaxAmmo() {
        return maxAmmo;
    }

    public String getId() {
        return id;
    }

    public String getProjectile() { 
        return projectile; 
    }

    public double getCooldown() {
        return cooldown;
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public int getFireLen() {
        return fireLen;
    }

    public boolean getIsFire() {
        return isFire;
    }

    public double getRange() {
        return range;
    }

    public int getDamage() {
        return damage;
    }

    public double getSpread() {
        return spread;
    }

    /// Setters

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public void setAttackSpeed(double attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLore(ArrayList<String> lore) {
        this.lore = lore;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setProjectile(String proj) {
        this.projectile = proj;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public void setProjectileSpeed(double projectileSpeed) {
        this.projectileSpeed = projectileSpeed;
    }

}