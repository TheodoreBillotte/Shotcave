package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.*;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class Armor extends ItemStack {

    public static final HashMap<String, Armor> armors = new HashMap<>();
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
        if (!armors.containsKey(id)) {
            DebugUtil.warning("Armor.getArmor: cannot find armor with id '" + id + "', returning null");
            return null;
        }
        return armors.get(id);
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
            armors.put(id, armor);
        }
    }

    public static boolean isArmor(ItemStack itemStack) {
        DataManager dataManager = new DataManager(itemStack);
        if (!dataManager.containsString("type"))
            return false;
        return dataManager.getString("type").equals("armor");
    }

    @Nullable
    public static Armor getHelmet(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getHelmet());
    }

    @Nullable
    public static Armor getChestplate(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getChestplate());
    }

    @Nullable
    public static Armor getLeggings(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getLeggings());
    }

    @Nullable
    public static Armor getBoots(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getArmor(entity.getEquipment().getBoots());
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

    @Nullable
    public static DataManager getHelmetData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getHelmet();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataManager getChestplateData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getChestplate();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataManager getLeggingsData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getLeggings();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataManager getBootsData(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        ItemStack itemStack = entity.getEquipment().getBoots();
        return getArmorData(itemStack);
    }

    @Nullable
    public static DataManager getArmorData(ItemStack itemStack) {
        if (itemStack == null) return null;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isArmor(itemStack))
            return null;
        return new DataManager(itemStack);
    }

    public static double getBulletDamage(LivingEntity entity) {
        double bulletDamage = 0;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            bulletDamage += helmet.getBulletDamage();
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            bulletDamage += chestplate.getBulletDamage();
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            bulletDamage += leggings.getBulletDamage();
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            bulletDamage += boots.getBulletDamage();
        }
        return bulletDamage;
    }

    public static double getMeleeDamage(LivingEntity entity) {
        double meleeDamage = 0;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            meleeDamage += helmet.getMeleeDamage();
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            meleeDamage += chestplate.getMeleeDamage();
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            meleeDamage += leggings.getMeleeDamage();
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            meleeDamage += boots.getMeleeDamage();
        }
        return meleeDamage;
    }

    public static double getCooldownReduction(LivingEntity entity) {
        double cooldownReduction = 0;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            cooldownReduction += helmet.getCooldownReduction();
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            cooldownReduction += chestplate.getCooldownReduction();
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            cooldownReduction += leggings.getCooldownReduction();
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            cooldownReduction += boots.getCooldownReduction();
        }
        return cooldownReduction;
    }

    public static double getAttackSpeedIncrease(LivingEntity entity) {
        double attackSpeedIncrease = 0;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            attackSpeedIncrease += helmet.getAttackSpeed();
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            attackSpeedIncrease += chestplate.getAttackSpeed();
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            attackSpeedIncrease += leggings.getAttackSpeed();
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            attackSpeedIncrease += boots.getAttackSpeed();
        }
        return attackSpeedIncrease;
    }

    public static double getSummonLifeDuration(LivingEntity entity) {
        if (entity == null)
            return 0;
        double SummonLifeDuration = 0;
        Armor helmet = getHelmet(entity);
        if (helmet != null) {
            SummonLifeDuration += helmet.getSummonLifeDuration();
        }
        Armor chestplate = getChestplate(entity);
        if (chestplate != null) {
            SummonLifeDuration += chestplate.getSummonLifeDuration();
        }
        Armor leggings = getLeggings(entity);
        if (leggings != null) {
            SummonLifeDuration += leggings.getSummonLifeDuration();
        }
        Armor boots = getBoots(entity);
        if (boots != null) {
            SummonLifeDuration += boots.getSummonLifeDuration();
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
        itemBuilder.getFlags().add(ItemFlag.HIDE_ARMOR_TRIM);
        itemBuilder.getFlags().add(ItemFlag.HIDE_DYE);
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
