package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.ILootCrateManager;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.ninesliced.shotcave.object.lootcrate.BeehiveLootCrateConfig;
import fr.ninesliced.shotcave.object.lootcrate.BlockLootCrateConfig;
import fr.ninesliced.shotcave.object.lootcrate.EnemyLootCrateConfig;
import fr.ninesliced.shotcave.object.lootcrate.LootCrateConfig;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

public class LootCrateManager implements ILootCrateManager {

    private static LootCrateManager instance;

    public static LootCrateManager getInstance() {
        if (instance == null) {
            instance = new LootCrateManager();
        }
        return instance;
    }

    public final ArrayList<ILootCrateConfig> lootCrateConfigs = new ArrayList<>();

    public void load() {
        LoggerUtil.info("loading loot crates...");
        YamlConfiguration config = Configs.getConfig("lootcrates");
        if (config == null) {
            LoggerUtil.warning("LootCrateManager.load: lootcrates.yml not found");
            return;
        }
        lootCrateConfigs.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configurationSection = Objects.requireNonNull(config.getConfigurationSection(id));
//            String crateType = configurationSection.getString("crate-type", "NORMAL");
            lootCrateConfigs.add(
                    new LootCrateConfig(configurationSection)
//                    switch (crateType) {
//                        case "NORMAL" -> new BlockLootCrateConfig(configurationSection);
//                        case "ENEMY" -> new EnemyLootCrateConfig(configurationSection);
//                        case "BEEHIVE" -> new BeehiveLootCrateConfig(configurationSection);
//                        default -> {
//                            LoggerUtil.warning("LootCrateManager.load: loot crate '" + id + "' was provided invalid crate-type: '" + crateType + "'");
//                            yield new BlockLootCrateConfig(configurationSection);
//                        }
//                    }
            );
        }
        LoggerUtil.info("loaded " + lootCrateConfigs.size() + " loot crates");
    }

    @Nullable
    public ILootCrateConfig getLootCrateConfig(String id) {
        if (id == null) {
            LoggerUtil.warning("LootCrateManager.getLootCrate: id provided is null");
            return null;
        }
        for (ILootCrateConfig lootCrateConfig : getLootCrateConfigs())
            if (lootCrateConfig.getId().equals(id))
                return lootCrateConfig;
        LoggerUtil.warning("LootCrateManager.getLootCrate: loot crate with id '" + id + "' not found.");
        return null;
    }

    public ArrayList<ILootCrateConfig> getLootCrateConfigs() {
        return lootCrateConfigs;
    }
}
