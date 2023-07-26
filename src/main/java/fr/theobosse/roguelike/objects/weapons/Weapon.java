package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Weapon {
    public static double LOW_AMMO_PERCENTAGE = 0.2;

    public static final List<Weapon> weapons = new ArrayList<>();

    private ConfigurationSection section;
    private String category;
    private String id;
    private String name;
    private String description;
    private int damage;
    private double speed;
    private double attackSpeed;
    private ArrayList<String> lore;

    private boolean isFire;
    private int fireLen;

    public Weapon(ConfigurationSection section) {
        ConfigurationSection itemSection = section.getConfigurationSection("item");
        if (itemSection == null) {
            String name = (section.getCurrentPath() == null) ? "[NULL]" : section.getCurrentPath();
            RogueLike.instance.getLogger().warning("WARNING: no item section found for '" +
                    name + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }
        ItemBuilder itemBuilder = new ItemBuilder(itemSection);

        this.section = section;
        this.id = section.getCurrentPath();

        this.name = itemBuilder.getName();
        if (!section.contains("category")) {
            RogueLike.instance.getLogger().warning("WARNING: no category provided for '" +
                    ((section.getCurrentPath() == null) ? "[NULL]" : section.getCurrentPath())
                    + "' weapon. Aborting constructor of Weapon."
            );
            return;
        }
        this.category = section.getString("category");
        this.description = section.getString("description", "");
        this.damage = section.getInt("damage", 5);
        this.speed = section.getDouble("speed", 0.0d);
        this.attackSpeed = section.getDouble("attack-speed", -1.0d);

        // Fire
        this.isFire = section.getBoolean("is-fire", false);
        this.fireLen = section.getInt("fire-len", 1);
    }

    @Nullable
    public static Weapon getWeapon(String id) {
        if (id == null) return null;
        for (Weapon wp : weapons)
            if (wp.id.equals(id))
                return wp;
        DebugUtil.warning("Weapon.getWeapon: cannot find weapon with id '" + id + "', returning null");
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
        if (! Weapon.isWeapon(itemStack)) {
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
            RogueLike.instance.getLogger().warning("WARNING: no weapons.yml file found. Aborting loading of weapons.");
            return;
        }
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

    public ItemStack buildGeneric() {
        ConfigurationSection itemSection = section.getConfigurationSection("item");
        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));
        setName(itemBuilder.getName());
        itemBuilder.setName(itemBuilder.getName());
        itemBuilder.setUnbreakable(true);
        lore = new ArrayList<>();
        lore.add("§a");

        if (damage != 0) {
            lore.add("§c☠ Damage : §a" + damage);
            //itemBuilder.setDamage(damage); // Uniquement pour armes melee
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
        ItemStack itemStack = itemBuilder.getItem();

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setString("type", "weapon");
        dataManager.setString("id", id);

        return itemStack;
    }

    public ItemStack build() {
        return this.buildGeneric();
    }

    public static boolean isWeapon(ItemStack itemStack) {
        DataManager dataManager = new DataManager(itemStack);
        if (!dataManager.containsString("type"))
            return false;
        return dataManager.getString("type").equals("weapon");
    }

    @Nullable
    public static DataManager getWeaponData(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        return getWeaponData(itemStack);
    }

    @Nullable
    public static DataManager getWeaponData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeapon(itemStack))
            return null;
        return new DataManager(itemStack);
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

    public String getId() {
        return id;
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

    public String getCategory() {
        return category;
    }
}