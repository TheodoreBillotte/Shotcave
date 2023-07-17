package fr.theobosse.roguelike.game.weapons;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.sound.SoundPlayer;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.*;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Weapon {
    public static double LOW_AMMO_PERCENTAGE = 0.2;

    public static final List<Weapon> weapons = new ArrayList<>();

    private final ConfigurationSection section;
    private final String category;
    private final String id;
    private int maxAmmo;
    private String name;
    private String description;
    private int damage;
    private double speed;
    private double attackSpeed;
    private double spread;
    private double numberBullets;
    private ArrayList<String> lore;

    // Projectiles
    private String projectile;
    private double projectileSpeed;
    private double cooldown;

    private boolean isFire;
    private int fireLen;

    // SFX
    private SoundPlayer soundShoot;
    private SoundPlayer soundNoAmmo;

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
        this.category = section.getString("category");
        this.description = section.getString("description", "");
        this.damage = section.getInt("damage", 5);
        this.speed = section.getDouble("speed", 0.0d);
        this.attackSpeed = section.getDouble("attack-speed", -1.0d);
        this.maxAmmo = section.getInt("max-ammo", 100);
        this.cooldown = section.getInt("cooldown", 1);
        this.spread = section.getDouble("spread", 0.0d);
        this.numberBullets = section.getInt("number-bullets", 1);

        // Fire
        this.isFire = section.getBoolean("is-fire", false);
        this.fireLen = section.getInt("fire-len", 1);

        // SFX
        ConfigurationSection soundSection = section.getConfigurationSection("sound");
        if (soundSection == null) {
            this.soundShoot = new SoundPlayer();
            this.soundNoAmmo = new SoundPlayer();
        } else {
            this.soundShoot = new SoundPlayer(soundSection.getConfigurationSection("shoot"));
            this.soundNoAmmo = new SoundPlayer(soundSection.getConfigurationSection("no-ammo"));
        }
    }

    @Nullable
    public static Weapon getWeapon(String id) {
        if (id == null) return null;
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
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            Weapon weapon;
            if (configSection == null)
                continue;

            weapon = switch (configSection.getString("category", "")) {
                case "raycast" -> new RaycastGun(configSection);
                case "projectile" -> new ProjectileGun(configSection);
                case "summoner" -> new SummonerGun(configSection);
                default -> new Weapon(configSection);
            };
            weapons.add(weapon);
        }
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
            lore.add("§6\uD83D\uDDE1 Attack speed : §a" + attackSpeed);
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
        if (container == null) {
            return false;
        }

        String id = container.getString("id");
        Weapon weapon = Weapon.getWeapon(id);
        DataManager weaponDataManager = Weapon.getWeaponData(player);

        World world = player.getWorld();
        Location playerLocation = player.getLocation();

        // check for Cooldown and Ammo
        if (player.getCooldown(itemStack.getType()) > 0 || weapon == null || weaponDataManager == null)
            return false;

        int ammo = weaponDataManager.getInt("ammo");
        if (ammo <= 0) {
            weapon.soundNoAmmo.play(playerLocation);
            return false;
        }

        // Remove ammo
        weaponDataManager.sub("ammo", 1);

        // Shoot bullet(s) (i.e. raycast, projectile, ...)
        for (int i=0; i < weapon.numberBullets; i++) {
            Location location = player.getLocation().clone();
            location.setPitch(location.getPitch() + (float) ((Math.random() * 2 - 1) * weapon.getSpread()));
            location.setYaw(location.getYaw() + (float) ((Math.random() * 2 - 1) * weapon.getSpread()));
            weapon.shootBullet(player, location.getDirection());
        }

        if (((double) ammo) / ((double) weapon.getMaxAmmo()) <= LOW_AMMO_PERCENTAGE) {
            weapon.soundNoAmmo.play(playerLocation);
        }
        weapon.soundShoot.play(playerLocation);
        // Reset cooldown
        player.setCooldown(itemStack.getType(), (int) weapon.getCooldown());
        return true;
    }

    public void shootBullet(Player player, Vector direction) {
        // Implement in subclass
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

    public double getCooldown() {
        return cooldown;
    }

    public int getFireLen() {
        return fireLen;
    }

    public boolean getIsFire() {
        return isFire;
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

    public String getCategory() {
        return category;
    }
}