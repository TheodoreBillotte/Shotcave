package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.*;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Armor extends ItemStack {

    public static final List<Armor> armors = new ArrayList<>();
    private final ConfigurationSection configSection;
    private final double speed;
    private final double defense;
    private final double defenseToughness;
    private final double maxHealth;
    private final double bulletDamage;
    private final double meleeDamage;
    private final double cooldownReduction;
    private final double attackSpeed;
    private final double summonLifeDuration;
    private final String id;
    private String name;
    private ArrayList<String> lore;


    public Armor(ConfigurationSection config) {
        this.configSection = config;
        this.id = config.getCurrentPath();
        this.defense = config.getDouble("defense", 1);
        this.defenseToughness = config.getDouble("defense-toughness", 0);
        this.speed = config.getDouble("speed", 0);
        this.maxHealth = config.getDouble("max-health", 0);

        this.bulletDamage = config.getDouble("bullet-damage", 0);
        this.meleeDamage = config.getDouble("melee-damage", 0);
        this.cooldownReduction = config.getDouble("cooldown-reduction", 0);
        this.attackSpeed = config.getDouble("attack-speed", 0);
        this.summonLifeDuration = config.getDouble("summon-life-duration", 0);

        ConfigurationSection itemSection = config.getConfigurationSection("item");

        if (itemSection == null) {
            String name = (config.getCurrentPath() == null) ? "[NULL]" : config.getCurrentPath();
            RogueLike.instance.getLogger().warning("WARNING: no item section found for '" +
                    name + "' armor. Aborting constructor of Armor."
            );
            return;
        }
        this.name = itemSection.getString("name");
    }

    public static Armor getArmor(String id) {
        if (id == null) return null;
        for (Armor am : armors) {
            if (am.id.equals(id))
                return am;
        }
        DebugUtil.warning("Armor.getArmor: cannot find armor with id '" + id + "', returning null");
        return null;
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("armors");
        if (config == null) {
            DebugUtil.warning("Armor.load: no armors.yml file found. Aborting loading of armors.");
            return;
        }
        armors.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;

            Armor armor = new Armor(configSection);
            armors.add(armor);
        }
    }

    public static boolean isArmor(ItemStack itemStack) {
        DataManager dataManager = new DataManager(itemStack);
        if (!dataManager.containsString("type"))
            return false;
        return dataManager.getString("type").equals("armor");
    }

    @Nullable
    public static Armor getHelmet(Player player) {
        return getArmor(player.getEquipment().getHelmet());
    }

    @Nullable
    public static Armor getChestplate(Player player) {
        return getArmor(player.getEquipment().getChestplate());
    }

    @Nullable
    public static Armor getLeggings(Player player) {
        return getArmor(player.getEquipment().getLeggings());
    }

    @Nullable
    public static Armor getBoots(Player player) {
        return getArmor(player.getEquipment().getBoots());
    }

    @Nullable
    public static Armor getArmor(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        if (!Armor.isArmor(itemStack)) {
            return null;
        }
        DataManager dataManager = new DataManager(itemStack);
        String id = dataManager.getString("id");
        if (id == null) {
            return null;
        }
        return getArmor(id);
    }

    public static DataManager getHelmetData(Player player) {
        ItemStack itemStack = player.getEquipment().getHelmet();
        return getArmorData(itemStack);
    }

    public static DataManager getChestplateData(Player player) {
        ItemStack itemStack = player.getEquipment().getChestplate();
        return getArmorData(itemStack);
    }

    public static DataManager getLeggingsData(Player player) {
        ItemStack itemStack = player.getEquipment().getLeggings();
        return getArmorData(itemStack);
    }

    public static DataManager getBootsData(Player player) {
        ItemStack itemStack = player.getEquipment().getBoots();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataManager getArmorData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isArmor(itemStack))
            return null;
        return new DataManager(itemStack);
    }

    public static double getPlayerBulletDamage(Player player) {
        double bulletDamage = 0;
        if (getHelmet(player) != null) {
            bulletDamage += getHelmet(player).getBulletDamage();
        }
        if (getChestplate(player) != null) {
            bulletDamage += getChestplate(player).getBulletDamage();
        }
        if (getLeggings(player) != null) {
            bulletDamage += getLeggings(player).getBulletDamage();
        }
        if (getBoots(player) != null) {
            bulletDamage += getBoots(player).getBulletDamage();
        }
        return bulletDamage;
    }

    public static double getPlayerMeleeDamage(Player player) {
        double meleeDamage = 0;
        if (getHelmet(player) != null) {
            meleeDamage += getHelmet(player).getMeleeDamage();
        }
        if (getChestplate(player) != null) {
            meleeDamage += getChestplate(player).getMeleeDamage();
        }
        if (getLeggings(player) != null) {
            meleeDamage += getLeggings(player).getMeleeDamage();
        }
        if (getBoots(player) != null) {
            meleeDamage += getBoots(player).getMeleeDamage();
        }
        return meleeDamage;
    }

    public static double getPlayerCooldownReduction(Player player) {
        double cooldownReduction = 0;
        if (getHelmet(player) != null) {
            cooldownReduction += getHelmet(player).getCooldownReduction();
        }
        if (getChestplate(player) != null) {
            cooldownReduction += getChestplate(player).getCooldownReduction();
        }
        if (getLeggings(player) != null) {
            cooldownReduction += getLeggings(player).getCooldownReduction();
        }
        if (getBoots(player) != null) {
            cooldownReduction += getBoots(player).getCooldownReduction();
        }
        return cooldownReduction;
    }

    public static double getPlayerAttackSpeedIncrease(Player player) {
        double attackSpeedIncrease = 0;
        if (getHelmet(player) != null) {
            attackSpeedIncrease += getHelmet(player).getAttackSpeed();
        }
        if (getChestplate(player) != null) {
            attackSpeedIncrease += getChestplate(player).getAttackSpeed();
        }
        if (getLeggings(player) != null) {
            attackSpeedIncrease += getLeggings(player).getAttackSpeed();
        }
        if (getBoots(player) != null) {
            attackSpeedIncrease += getBoots(player).getAttackSpeed();
        }
        return attackSpeedIncrease;
    }

    public static double getPlayerSummonLifeDuration(Player player) {
        double SummonLifeDuration = 0;
        if (getHelmet(player) != null) {
            SummonLifeDuration += getHelmet(player).getSummonLifeDuration();
        }
        if (getChestplate(player) != null) {
            SummonLifeDuration += getChestplate(player).getSummonLifeDuration();
        }
        if (getLeggings(player) != null) {
            SummonLifeDuration += getLeggings(player).getSummonLifeDuration();
        }
        if (getBoots(player) != null) {
            SummonLifeDuration += getBoots(player).getSummonLifeDuration();
        }
        return SummonLifeDuration;
    }

    public ItemStack build() {
        ConfigurationSection itemSection = configSection.getConfigurationSection("item");

        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));

        itemBuilder.setName(itemBuilder.getName());
        itemBuilder.setUnbreakable(true);

        ItemLore itemLore = new ItemLore();
        if (defense != 0) {
//            itemLore.add("§e\uD83D\uDEE1 Defense: §a" + defense, 2);
            itemLore.add(Text.format("armor.lore.defense", defense), 2);
            itemBuilder.setDefense(defense);
        }
        if (defenseToughness != 0) {
//            itemLore.add("§e⛨ Defense Toughness: §a" + defenseToughness, 2);
            itemLore.add(Text.format("armor.lore.defense-toughness", defenseToughness), 2);
            itemBuilder.setDefenseToughness(defenseToughness);
        }
        if (maxHealth != 0) {
//            itemLore.add("§c❤ Max Health: §a" + maxHealth + " ❤", 3);
            itemLore.add(Text.format("armor.lore.max-health", maxHealth), 3);
            itemBuilder.setmaxHealth(maxHealth);
        }
        if (bulletDamage != 0) {
//            itemLore.add("§4\uD83C\uDFF9 Bullet Damage: §a +" + bulletDamage + "%", 4);
            itemLore.add(Text.format("armor.lore.bullet-damage", bulletDamage), 4);
        }
        if (meleeDamage != 0) {
            itemLore.add(Text.format("armor.lore.melee-damage", meleeDamage), 4);
        }
        if (cooldownReduction != 0) {
            itemLore.add(Text.format("armor.lore.cooldown-reduction", cooldownReduction), 4);
        }
        if (attackSpeed != 0) {
            itemLore.add(Text.format("armor.lore.attack-speed", attackSpeed), 4);
        }
        if (summonLifeDuration != 0) {
            itemLore.add(Text.format("armor.lore.ally-lifespan", summonLifeDuration), 4);
        }
        if (speed != 0) {
            itemLore.add(Text.format("armor.lore.speed", speed), 5);
            itemBuilder.setSpeed((speed / 100) * 0.2);
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        ItemStack itemStack = itemBuilder.getItem();

        itemLore.applyLore(itemStack);

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setString("type", "armor");
        dataManager.setString("id", id);
        dataManager.setBoolean("picked-up", false);

        return itemStack;
    }

    private double getDefense() {
        return defense;
    }

    public double getDefenseToughness() {
        return defenseToughness;
    }

    public double getBulletDamage() {
        return bulletDamage;
    }

    public double getSummonLifeDuration() {
        return summonLifeDuration;
    }

    public double getMeleeDamage() {
        return meleeDamage;
    }

    public double getCooldownReduction() {
        return cooldownReduction;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public ArrayList<String> getLore() {
        return lore;
    }

    public double getSpeed() {
        return speed;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public ConfigurationSection getConfigSection() {
        return configSection;
    }
}
