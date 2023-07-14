package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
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
    private String itemClass;
    private double speed;
    private double attackSpeed;
    private ArrayList<String> lore;

    // Projectiles
    private String projectile;
    private double projectileSpeed;
    private double cooldown;

    private int isFire;
    private int fireLen;

    public Weapon(ConfigurationSection section) {
        ConfigurationSection itemSection = section.getConfigurationSection("item");
        ItemBuilder ib = new ItemBuilder(itemSection);

        this.section = section;
        this.id = section.getCurrentPath();

        this.name = ib.getName();
        this.description = section.getString("description");
        this.itemClass = section.getString("class");
        this.damage = section.getInt("damage");
        this.speed = section.getDouble("speed");
        this.attackSpeed = section.getDouble("attack-speed");
        this.maxAmmo = section.getInt("ammo");
        this.cooldown = section.getInt("cooldown");

        // Fire
        this.isFire = section.getInt("is-fire");
        this.fireLen = section.getInt("fire-len");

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
            lore.add("§c§l☠ Damage : §c" + damage);
            itemBuilder.setDamage(damage);
        } if (speed != 0) {
            lore.add("§b§l☄ Speed : §b" + speed);
            itemBuilder.setSpeed(speed * 0.2);
        } if (attackSpeed != 0) {
            lore.add("§6§lAttack speed : §6" + attackSpeed);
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
        NamespacedKey key = new NamespacedKey(RogueLike.instance, "weapon");
        if (! itemMeta.getPersistentDataContainer().getKeys().contains(key))
            return false;
        return itemMeta.getPersistentDataContainer().get(key, PersistentDataType.BOOLEAN);
    }

    public static boolean shoot(Player player) {
        World world = player.getWorld();
        Location loc = player.getEyeLocation();

        ItemStack itemStack = player.getInventory().getItemInMainHand();
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return false;

        if (!isWeapon(itemMeta))
            return false;

        NamespacedKey key = new NamespacedKey(RogueLike.instance, "name");
        PersistentDataContainer container = itemMeta.getPersistentDataContainer();
        String id = container.get(key, PersistentDataType.STRING);
        Weapon weapon = Weapon.getWeapon(id);

        // check for cooldown
        if (player.getCooldown(itemStack.getType()) > 0)
            return false;

        if (weapon == null)
            return false;
        if (weapon.getProjectile() == null)
            return false;

        double projSpeed = weapon.getProjectileSpeed();

        // Create & spawn arrow
        Projectile p = (Projectile) world.spawnEntity(loc, EntityType.fromName(weapon.getProjectile()));

        Vector dirVec = player.getLocation().getDirection().normalize().multiply(projSpeed);
        p.setVelocity(dirVec);

        // Reset cooldown
        player.setCooldown(itemStack.getType(), (int) weapon.getCooldown());
        return true
    }

    public String getItemClass() {
        return itemClass;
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

    public void setItemClass(String itemClass) {
        this.itemClass = itemClass;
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

    public int getFireLen() {
        return fireLen;
    }

    public int getIsFire() {
        return isFire;
    }
}