package fr.theobosse.shotcave.loot;

import fr.theobosse.shotcave.api.loots.ILootEntry;
import fr.theobosse.shotcave.api.loots.ILootTableManager;
import fr.theobosse.shotcave.api.loots.IRandomLaw;
import fr.theobosse.shotcave.loot.loot_entries.*;
import fr.theobosse.shotcave.loot.random_laws.RandomLawDrop;
import fr.theobosse.shotcave.loot.random_laws.RandomLawWeighted;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;


/**
 * Manages a loot table, for mob drops, crate drops, etc.
 */
public class LootTableManager implements ILootTableManager {
    private final String name;
    private final ArrayList<ILootEntry> lootEntries;
    private final IRandomLaw randomLaw;

    public LootTableManager(String lootId) {
        this(LootTableManager.getLootTableConfigById(lootId));
    }

    public LootTableManager(ConfigurationSection configSection) {
        if (configSection == null) {
            DebugUtil.warning("LootTableManager.<init>: null configuration section");
        }
        assert configSection != null;
        ConfigurationSection entriesConfig = configSection.getConfigurationSection("entries");
        assert entriesConfig != null;

        this.name = configSection.getName();

        // Load loot entries
        lootEntries = new ArrayList<>();
        for (String entryName : entriesConfig.getKeys(false)) {
            ConfigurationSection lootConfig = entriesConfig.getConfigurationSection(entryName);
            if (lootConfig == null) {
                DebugUtil.warning("LootTableManager.<init>: loot entry '" + entryName + "' is null");
                continue;
            }
            lootEntries.add(getLootEntry(lootConfig));
        }

        // Load randomness law
        RandomType randomType;
        String randomTypeName;
        if (configSection.contains("random-type")) {
            randomType = RandomType.valueOf(configSection.getString("random-type"));
            randomTypeName = configSection.getString("random-type");
        } else {
            randomType = RandomType.DROP;
            randomTypeName = "DROP (defaulted)";
        }

        if (configSection.contains("type")) {
            DebugUtil.warning("Loot table '" + this.name + "' contains 'name' field, did you mean random-type ?");
        }

        IRandomLaw law = null;
        switch (randomType) {
            case DROP -> law = new RandomLawDrop();
            case WEIGHTED -> {
                Vector2i quantity = ConfigUtils.getRange(configSection, "quantity", 1);
                law = new RandomLawWeighted(quantity.x, quantity.y);
            }
            default -> DebugUtil.warning("LootTableManager.<init>: random type '" + randomTypeName + "' not found for '" + configSection.getName() + "', defaulting to null");
        }
        randomLaw = law;
    }

    public LootTableManager() {
        //DebugUtil.warning("LootTableManager.<init>: empty LootTableManager created");
        this.name = "";
        this.lootEntries = new ArrayList<>();
        this.randomLaw = new RandomLawDrop();
    }

    public static ILootEntry getLootEntry(ConfigurationSection lootConfig) {
        // Load loot entry
        if (!lootConfig.contains("type"))
            DebugUtil.warning("LootEntry.getLootEntry: no type found, defaulting to item");

        LootType lootType = LootType.valueOf(lootConfig.getString("type", "item"));

        switch (lootType) {
            case EMPTY -> {
                return new LootEntryEmpty(lootConfig);
            }
            case ITEM -> {
                return new LootEntryCollectibleItem(lootConfig);
            }
            case WEAPON -> {
                return new LootEntryWeapon(lootConfig);
            }
            case ARMOR -> {
                return new LootEntryArmor(lootConfig);
            }
            case AMMO -> {
                return new LootEntryAmmo(lootConfig);
            }
            case HEALTH -> {
                return new LootEntryHealth(lootConfig);
            }
            case MONEY -> {
                return new LootEntryMoney(lootConfig);
            }
            case KEY -> {
                return new LootEntryKey(lootConfig);
            }
            case LOOT_TABLE -> {
                return new LootEntryLootTable(lootConfig);
            }
            default -> {
                DebugUtil.warning("LootTableManager.getLootEntry: provided loot type is invalid (" + lootType + "), in configuration section '" + lootConfig.getName() + "'.");
                return null;
            }
        }
    }

    /**
     * Returns an ItemStack from a loot entry configuration. Please note that this doesn't return a random item.
     * @param entryConfig The configuration section to read from
     * @return The ItemStack corresponding to the configuration section
     */
    public static ItemStack getItemFromLootEntry(ConfigurationSection entryConfig) {
        ILootEntry lootEntry = getLootEntry(entryConfig);
        if (lootEntry == null) {
            DebugUtil.warning("LootTableManager.getItemFromLootEntry: Loot entry is null");
            return null;
        }

        return lootEntry.getItemStack();
    }

    public static ConfigurationSection getLootTableConfigById(String id) {
        YamlConfiguration config = Configs.getConfig("loots");
        if (config == null) {
            DebugUtil.warning("LootTableManager.getLootConfigById: 'loots.yml' cannot be found");
            return null;
        }
        if (!config.contains(id)) {
            DebugUtil.warning("LootTableManager.getLootConfigById: field '" + id + "' does not exist in loots.yml");
            return null;
        }
        return config.getConfigurationSection(id);
    }

    public ArrayList<ItemStack> getRandomItems() {
        if (this.randomLaw == null) {
            DebugUtil.warning("LootTableManager.getRandomItems: randomLaw is null for '" + this.name + "'");
            return null;
        }
        return this.randomLaw.getRandomItems(this.lootEntries);
    }

    public ArrayList<Item> dropRandomItems(Location location) {
        return this.dropRandomItems(location, true);
    }
    public ArrayList<Item> dropRandomItems(Location location, boolean showNametags) {
        return this.randomLaw.dropRandomItems(this.lootEntries, location, showNametags);
    }

    public ArrayList<ILootEntry> getLootEntries() {
        return lootEntries;
    }

    public IRandomLaw getRandomLaw() {
        return randomLaw;
    }

    public String getName() {
        return name;
    }
}
