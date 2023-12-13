package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.api.object.lootcrate.ILootCrate;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.sound.SoundPlayer;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

public abstract class LootCrate  implements ILootCrate {
    public static final ArrayList<LootCrate> lootCrates = new ArrayList<>();
    private final String id;
    private final String lootTableId;
    private final Material blockMaterial;
    private final LootTableContainer lootTable;
    protected final SoundPlayer breakSoundPlayer;

    public LootCrate(ConfigurationSection lootTableConfig) {
        this.id = lootTableConfig.getName();
        this.blockMaterial = Material.getMaterial(lootTableConfig.getString("block", "MAGENTA_GLAZED_TERRACOTTA"));

        if (lootTableConfig.contains("loot-id")) {
            this.lootTableId = lootTableConfig.getString("loot-id");
            this.lootTable = new LootTableContainer(this.lootTableId);
        } else {
            LoggerUtil.warning("LootCrate constructor: No loot table id provided for '" + this.id + "'");
            this.lootTableId = "INVALID_ID";
            this.lootTable = new LootTableContainer();
        }

        if (lootTableConfig.contains("sound.break")) {
            this.breakSoundPlayer = new SoundPlayer(lootTableConfig.getConfigurationSection("sound.break"));
        } else {
            this.breakSoundPlayer = new SoundPlayer(Sound.BLOCK_GLASS_BREAK, 0.8, 0.5, 0.1);
        }
    }

    public abstract void open(Block block, LivingEntity opener);

    public static void load() {
        LoggerUtil.info("LootCrate.load: loading loot crates...");
        YamlConfiguration config = Configs.getConfig("lootcrates");
        if (config == null) {
            LoggerUtil.warning("LootCrate.load: lootcrates.yml not found");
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
                        LoggerUtil.warning("LootCrate.load: loot crate '" + id + "' was provided invalid crate-type: '" + crateType + "'");
                        yield new BlockLootCrate(configurationSection);
                    }
                }
            );
        }
        LoggerUtil.info("LootCrate.load: loaded " + lootCrates.size() + " loot crates");
    }

    @Nullable
    public static LootCrate getLootCrate(String id) {
        if (id == null) {
            LoggerUtil.warning("LootCrate.getLootCrate: id provided is null");
            return null;
        }
        for (LootCrate lootCrate : lootCrates)
            if (lootCrate.getId().equals(id)) return lootCrate;
        LoggerUtil.warning("LootCrate.getLootCrate: loot crate with id '" + id + "' not found.");
        return null;
    }

    @Nullable
    public static LootCrate getLootCrate(TileState tileState) {
        DataContainer dataContainer = new DataContainer(tileState);
        if (!dataContainer.containsString("type"))
            return null;
        if (!dataContainer.getString("type").equals("loot-crate"))
            return null;
        if (!dataContainer.containsString("loot-crate-id"))
            return null;
        return getLootCrate(dataContainer.getString("loot-crate-id"));
    }

    @Nullable
    public static LootCrate getLootCrate(Block block) {
        if (!(block.getState() instanceof TileState)) {
            //DebugUtil.warning("LootCrate.getLootCrate: block state is not instance of TileState. Returning null.");
            return null;
        }
        return getLootCrate((TileState) block.getState());
    }

    public static boolean isLootCrate(Block block) {
        if (!(block.getState() instanceof TileState tileState)) {
            return false;
        }
        DataContainer dataContainer = new DataContainer(tileState);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("loot-crate");
    }

    public static void onShot(Block block, LivingEntity source) {
        LootCrate lootCrate = getLootCrate(block);
        if (lootCrate == null) {
            LoggerUtil.warning("LootCrate.onShot: lootCrate.getLootCrate returned null. Aborting.");
            return;
        }
        IGame game = ShotcaveGameManager.getGameStatic(source);
        if (game == null)
            return;
        lootCrate.open(block, source);
    }

    public static ArrayList<LootCrate> getLootCrates() {
        return lootCrates;
    }

    public void create(Location loc) {
        loc.getBlock().setType(this.blockMaterial);

        Block block = loc.getBlock();
        if (!(block.getState() instanceof TileState tileState)) {
            LoggerUtil.warning("LootCrate.create: loot crate block material is not of type TileState! Please " +
                    "use a block in the 'lootcrates.yml' config file that is an instance of TileState, like a barrel, " +
                    "chest, etc. Aborting creation of loot crate.");
            return;
        }

        DataContainer data = new DataContainer(tileState);
        data.setString("type", "loot-crate");
        data.setString("loot-crate-id", this.getId());
        data.setString("loot-table-id", this.lootTableId);
    }

    protected void breakBlock(Block block) {
        block.setType(Material.AIR);
        block.getWorld().spawnParticle(Particle.BLOCK_DUST, block.getLocation().add(.5, .5, .5), 64, .5, .5, .5,
                this.getBlockMaterial().createBlockData());
    }

    public String getId() {
        return this.id;
    }

    @Nullable
    public LootTableContainer getLootTable() {
        return lootTable;
    }

    public Material getBlockMaterial() {
        return blockMaterial;
    }

    public String getLootTableId() {
        return lootTableId;
    }
}
