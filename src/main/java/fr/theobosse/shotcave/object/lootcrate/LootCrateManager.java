package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

public class LootCrateManager {

    public static final ArrayList<LootCrate> lootCrates = new ArrayList<>();
    public static void load() {
        LoggerUtil.info("loading loot crates...");
        YamlConfiguration config = Configs.getConfig("lootcrates");
        if (config == null) {
            LoggerUtil.warning("LootCrateManager.load: lootcrates.yml not found");
            return;
        }
        lootCrates.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configurationSection = Objects.requireNonNull(config.getConfigurationSection(id));
            String crateType = configurationSection.getString("crate-type", "NORMAL");
            lootCrates.add(
                    switch (crateType) {
                        case "NORMAL" -> new BlockLootCrate(configurationSection);
                        case "ENEMY" -> new EnemyLootCrate(configurationSection);
                        case "BEEHIVE" -> new BeehiveLootCrate(configurationSection);
                        default -> {
                            LoggerUtil.warning("LootCrateManager.load: loot crate '" + id + "' was provided invalid crate-type: '" + crateType + "'");
                            yield new BlockLootCrate(configurationSection);
                        }
                    }
            );
        }
        LoggerUtil.info("loaded " + lootCrates.size() + " loot crates");
    }

    @Nullable
    public static LootCrate getLootCrate(String id) {
        if (id == null) {
            LoggerUtil.warning("LootCrateManager.getLootCrate: id provided is null");
            return null;
        }
        for (LootCrate lootCrate : lootCrates)
            if (lootCrate.getId().equals(id)) return lootCrate;
        LoggerUtil.warning("LootCrateManager.getLootCrate: loot crate with id '" + id + "' not found.");
        return null;
    }

//    @Nullable
//    public static LootCrate getLootCrate(TileState tileState) {
//        DataContainer dataContainer = new DataContainer(tileState);
//        if (!dataContainer.containsString("type"))
//            return null;
//        if (!dataContainer.getString("type").equals("loot-crate"))
//            return null;
//        if (!dataContainer.containsString("loot-crate-id"))
//            return null;
//        return getLootCrate(dataContainer.getString("loot-crate-id"));
//    }

//    @Nullable
//    public static LootCrate getLootCrate(Block block) {
//        if (!(block.getState() instanceof TileState)) {
//            //DebugUtil.warning("LootCrateManager.getLootCrate: block state is not instance of TileState. Returning null.");
//            return null;
//        }
//        return getLootCrate((TileState) block.getState());
//    }
    public static LootCrate getLootCrate(IGame game, Block block) {
        return game.getLootCrate(block);
    }

    public static boolean isLootCrate(IGame game, Block block) {
        return game.getLootCrate(block) != null;
//        if (!(block.getState() instanceof TileState tileState)) {
//            return false;
//        }
//        DataContainer dataContainer = new DataContainer(tileState);
//        if (!dataContainer.containsString("type"))
//            return false;
//        return dataContainer.getString("type").equals("loot-crate");
    }

    public static void onShot(Block block, IGameEntity source) {
        LootCrate lootCrate = getLootCrate(source.getGame(), block);
        if (lootCrate == null) {
            LoggerUtil.warning("LootCrateManager.onShot: LootCrateManager.getLootCrate returned null. Aborting.");
            return;
        }
        lootCrate.open(block, source);
    }

    public static ArrayList<LootCrate> getLootCrates() {
        return lootCrates;
    }
}
