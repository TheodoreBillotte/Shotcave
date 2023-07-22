package fr.theobosse.roguelike.game.loot;

import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

/**
 * The type of randomness used for the loot table.
 * `DROP`: Default value. Will cycle through all entries and add them to an ArrayList depending on their probability.
 * `WEIGHTED`: Will generate `quantity` items where the `weight` of each entry affects how likely they are to be chosen.
 */
enum RandomType {
    DROP,
    WEIGHTED
}

/**
 * Manages a loot table, for mob drops, crate drops, etc.
 */
public class LootTableManager {
    private final ArrayList<LootEntry> lootEntries;
    private int sumWeights;
    private RandomType randomType;
    private RandomLaw randomLaw;

    public LootTableManager(ConfigurationSection configSection) {
        ConfigurationSection entriesConfig = configSection.getConfigurationSection("entries");
        assert entriesConfig != null;

        // Load loot entries
        lootEntries = new ArrayList<>();
        for (String entryName : entriesConfig.getKeys(false)) {
            ConfigurationSection lootConfig = entriesConfig.getConfigurationSection(entryName);
            lootEntries.add(getLootEntry(lootConfig));
        }

        // Load randomness law
        if (configSection.contains("random-type")) {
            randomType = RandomType.valueOf(configSection.getString("random-type"));
        } else {
            randomType = RandomType.DROP;
        }

        RandomLaw law = null;
        switch (randomType) {
            case DROP -> law = new RandomLawDrop();
            case WEIGHTED -> {
                int quantity = configSection.getInt("quantity", 1);
                law = new RandomLawWeighted(quantity);
            }
        }
        randomLaw = law;
    }

    public LootTableManager() {
        this.lootEntries = new ArrayList<>();
    }

    public ArrayList<ItemStack> getRandomItems() {
        return this.randomLaw.getRandomItems(this.lootEntries);
    }

    public void dropRandomItems(Location location) {
        assert location.getWorld() != null;
        for (LootEntry lootEntry : lootEntries) {
            double probability = lootEntry.getProbability();
            double r = Math.random();
            if (r <= probability) {
                lootEntry.dropItem(location);
            }
        }
    }

    public static LootEntry getLootEntry(ConfigurationSection lootConfig) {
        // Load loot entry
        LootType lootType = LootType.valueOf(lootConfig.getString("type", "item"));

        switch (lootType) {
            case EMPTY -> {
                return new LootEntryEmpty(lootConfig);
            }
            case ITEM -> {
                return new LootEntryItem(lootConfig);
            }
            case WEAPON -> {
                return new LootEntryWeapon(lootConfig);
            }
            case AMMO -> {
                return new LootEntryAmmo(lootConfig);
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

    public static ItemStack getItemFromLootEntry(ConfigurationSection entryConfig) {
        LootEntry lootEntry = getLootEntry(entryConfig);
        if (lootEntry == null) {
            DebugUtil.warning("LootTableManager.getItemFromLootEntry: Loot entry is null");
            return null;
        }

        return lootEntry.getItemStack();
    }
}
