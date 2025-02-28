package fr.ninesliced.shotcave.game.loot;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootEntry;
import fr.ninesliced.shotcave.api.loots.ILootTableContainer;
import fr.ninesliced.shotcave.api.loots.IRandomLaw;
import fr.ninesliced.shotcave.api.loots.RandomType;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.game.loot.random_law.RandomLawDrop;
import fr.ninesliced.shotcave.game.loot.random_law.RandomLawWeighted;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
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
    private final boolean isAdaptive;
    private final double adaptiveRerollProbability;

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
        this.isAdaptive = configSection.contains("adaptive");
        this.adaptiveRerollProbability = configSection.getDouble("adaptive.reroll-chance", 1.0) / 100.0;

        // Load loot entries
        this.lootEntries = new ArrayList<>();
        for (String entryName : entriesConfig.getKeys(false)) {
            ConfigurationSection lootConfig = entriesConfig.getConfigurationSection(entryName);
            if (lootConfig == null) {
                LoggerUtil.warning("LootTableContainer.<init>: loot entry '" + entryName + "' is null");
                continue;
            }
            this.lootEntries.add(LootTableManager.getLootEntry(lootConfig));
        }

        // Load randomness law
        RandomType randomType;
        String randomTypeName;
        if (configSection.contains("random-type")) {
            randomType = RandomType.valueOf(configSection.getString("random-type").toUpperCase());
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
        this.randomLaw = law;
    }

    public LootTableContainer() {
        //DebugUtil.warning("LootTableManager.<init>: empty LootTableManager created");
        this.name = "";
        this.lootEntries = new ArrayList<>();
        this.randomLaw = new RandomLawDrop();
        this.isAdaptive = false;
        this.adaptiveRerollProbability = 0.0;
    }

    @Override
    public ArrayList<ItemStack> getRandomItems(IGame game) {
        if (this.randomLaw == null) {
            LoggerUtil.warning("LootTableContainer.getRandomItems: randomLaw is null for '" + this.name + "'");
            return null;
        }
        ArrayList<ItemStack> items = new ArrayList<>();
        items.addAll(this.randomLaw.getRandomItems(game, this.lootEntries));

        int n = this.isAdaptive ? game.getPlayers().size()-1 : 0;
        for (int i = 0; i < n; i++) {
            if (game.getMath().randDoubleUnit() < this.adaptiveRerollProbability) {
                items.addAll(this.randomLaw.getRandomItems(game, this.lootEntries));
            }
        }
        return items;
    }

    @Override
    public ArrayList<IGameEntity> dropRandomItems(IGame game, Location location) {
        return this.dropRandomItems(game, location, true);
    }

    @Override
    public ArrayList<IGameEntity> dropRandomItems(IGame game, Location location, boolean showNametags) {
        ArrayList<IGameEntity> items = new ArrayList<>();
        items.addAll(this.randomLaw.dropRandomItems(game, this.lootEntries, location, showNametags));

        int n = this.isAdaptive ? game.getPlayers().size()-1 : 0;
        for (int i = 0; i < n; i++) {
            if (game.getMath().randDoubleUnit() < this.adaptiveRerollProbability) {
                items.addAll(this.randomLaw.dropRandomItems(game, this.lootEntries, location, showNametags));
            }
        }
        return items;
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

    public double getAdaptiveRerollProbability() {
        return adaptiveRerollProbability;
    }
}
