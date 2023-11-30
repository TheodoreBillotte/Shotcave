package fr.theobosse.shotcave.game.loot;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.*;
import fr.theobosse.shotcave.game.loot.random_law.RandomLawDrop;
import fr.theobosse.shotcave.game.loot.random_law.RandomLawWeighted;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;

/**
 * Manages a loot table, for mob drops, crate drops, etc.
 */
public class LootTableContainer implements ILootTableContainer {
    private final String name;
    private final ArrayList<ILootEntry> lootEntries;
    private final IRandomLaw randomLaw;

    public LootTableContainer(String lootId) {
        this(LootTableManager.getLootTableConfigById(lootId));
    }

    public LootTableContainer(ConfigurationSection configSection) {
        if (configSection == null) {
            LoggerUtil.warning("LootTableContainer.<init>: null configuration section");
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
                LoggerUtil.warning("LootTableContainer.<init>: loot entry '" + entryName + "' is null");
                continue;
            }
            lootEntries.add(LootTableManager.getLootEntry(lootConfig));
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
            LoggerUtil.warning("Loot table '" + this.name + "' contains 'name' field, did you mean random-type ?");
        }

        IRandomLaw law = null;
        switch (randomType) {
            case DROP -> law = new RandomLawDrop();
            case WEIGHTED -> {
                Vector2i quantity = ConfigUtils.getRangeInt(configSection, "amount", 1);
                configSection.getDouble("");
                law = new RandomLawWeighted(quantity.x, quantity.y);
            }
            default -> LoggerUtil.warning("LootTableContainer.<init>: random type '" + randomTypeName + "' not found for '" + configSection.getName() + "', defaulting to null");
        }
        randomLaw = law;
    }

    public LootTableContainer() {
        //DebugUtil.warning("LootTableManager.<init>: empty LootTableManager created");
        this.name = "";
        this.lootEntries = new ArrayList<>();
        this.randomLaw = new RandomLawDrop();
    }

    @Override
    public ArrayList<ItemStack> getRandomItems(IGame game) {
        if (this.randomLaw == null) {
            LoggerUtil.warning("LootTableContainer.getRandomItems: randomLaw is null for '" + this.name + "'");
            return null;
        }
        return this.randomLaw.getRandomItems(game, this.lootEntries);
    }

    @Override
    public ArrayList<Item> dropRandomItems(IGame game, Location location) {
        return this.dropRandomItems(game, location, true);
    }

    @Override
    public ArrayList<Item> dropRandomItems(IGame game, Location location, boolean showNametags) {
        return this.randomLaw.dropRandomItems(game, this.lootEntries, location, showNametags);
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
