package fr.ninesliced.shotcave.game.loot;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootEntry;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.loots.LootType;
import fr.ninesliced.shotcave.game.loot.loot_entry.*;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class LootTableManager {

    public static ILootEntry getLootEntry(ConfigurationSection lootConfig) {
        // Load loot entry
        if (!lootConfig.contains("type"))
            LoggerUtil.warning("LootTableManager.getLootEntry: no type found, defaulting to item");

        LootType lootType;
        try {
            lootType = LootType.valueOf(lootConfig.getString("type", "item").toUpperCase());
        } catch (Exception e) {
            lootType = LootType.EMPTY;
            LoggerUtil.warning("LootTableManager.getLootEntry: loot type '" + lootConfig.getString("type", "[NONE DEFINED]") + "' invalid");
        }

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
                LoggerUtil.warning("LootTableManager.getLootEntry: provided loot type is invalid (" + lootType + "), in configuration section '" + lootConfig.getName() + "'.");
                return null;
            }
        }
    }

    /**
     * Returns an ItemStack from a loot entry configuration. Please note that this doesn't return a random item.
     * @param entryConfig The configuration section to read from
     * @return The ItemStack corresponding to the configuration section
     */
    public static ItemStack getItemFromLootEntry(IGame game, ConfigurationSection entryConfig) {
        ILootEntry lootEntry = getLootEntry(entryConfig);
        if (lootEntry == null) {
            LoggerUtil.warning("LootTableManager.getItemFromLootEntry: Loot entry is null");
            return null;
        }

        // FIXME SCOTCH!!! instead, have an item loader class that is used by lootentry, not the opposite way like we're doing!!!
        return lootEntry.getItemStack(game);
    }


    public static ConfigurationSection getLootTableConfigById(String id) {
        YamlConfiguration config = Configs.getConfig("loottables");
        if (config == null) {
            LoggerUtil.warning("LootTableManager.getLootConfigById: 'loottables.yml' cannot be found");
            return null;
        }
        if (!config.contains(id)) {
            LoggerUtil.warning("LootTableManager.getLootConfigById: field '" + id + "' does not exist in loottables.yml");
            return null;
        }
        return config.getConfigurationSection(id);
    }

    public static ILootTableContainer getLootEntry(String id) {
        ConfigurationSection lootConfig = getLootTableConfigById(id);
        if (lootConfig == null) {
            LoggerUtil.warning("LootTableManager.getLootEntryById: loot config is null");
            return null;
        }
        return new LootTableContainer(lootConfig);
    }
}
