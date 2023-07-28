package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Armor {

    public static final List<Armor> armors = new ArrayList<>();
    private final ConfigurationSection configSection;
    private final double speed;
    private final double defence;
    private final double defenceToughness;
    private final double maxHealth;
    private final String id;
    private String name;
    private ArrayList<String> lore;


    public Armor(ConfigurationSection config) {

        this.configSection = config;

        this.id = config.getCurrentPath();

        this.defence = config.getDouble("defence",1);

        this.defenceToughness = config.getDouble("defence-toughness",1);

        this.speed = config.getDouble("speed",0);

        this.maxHealth = config.getDouble("max-health",0);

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
        for (Armor am : armors)
            if (am.id.equals(id))
                return am;
        DebugUtil.warning("Armor.getArmor: cannot find armor with id '" + id + "', returning null");
        return null;
    }

    public ItemStack build() {
        ConfigurationSection itemSection = configSection.getConfigurationSection("item");

        ItemBuilder itemBuilder = new ItemBuilder(Objects.requireNonNull(itemSection));

        itemBuilder.setName(itemBuilder.getName());
        itemBuilder.setUnbreakable(true);
        lore = new ArrayList<>();
        lore.add("§a");

        if (defence != 0) {
            lore.add("§c☠ Defence : §a" + defence);
            itemBuilder.setDefence(defence);
        }
        if (defenceToughness != 0){
            lore.add("§c☠ Defence Toughness: §a" + defenceToughness);
            itemBuilder.setDefenceToughness(defenceToughness);
        }
        if (maxHealth != 0){
            lore.add("§c❤ Max Health: §a" + maxHealth);
            itemBuilder.setmaxHealth(maxHealth);
        }
        if (speed != 0) {
            lore.add("§b☄ Speed : §a" + speed);
            itemBuilder.setSpeed(speed * 0.2);
        }

        itemBuilder.getFlags().add(ItemFlag.HIDE_ATTRIBUTES);
        itemBuilder.getFlags().add(ItemFlag.HIDE_UNBREAKABLE);
        itemBuilder.getLore().addAll(lore);
        ItemStack itemStack = itemBuilder.getItem();

        DataManager dataManager = new DataManager(itemStack);
        dataManager.setString("type", "armor");
        dataManager.setString("id", id);

        return itemStack;
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("armors");
        if (config == null) {
            RogueLike.instance.getLogger().warning("WARNING: no armors.yml file found. Aborting loading of armors.");
            return;
        }
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            Armor armor;
            if (configSection == null)
                continue;

            armor = new Armor(configSection);

            armors.add(armor);
        }
    }
    private double getDefence() { return defence;}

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
