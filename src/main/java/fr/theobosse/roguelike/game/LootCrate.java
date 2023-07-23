package fr.theobosse.roguelike.game;

import fr.theobosse.roguelike.game.loot.LootTableManager;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

public class LootCrate {
    private final String id;
    private final String lootTableId;
    private final Material blockMaterial;
    private final LootTableManager lootTable;

    public static ArrayList<LootCrate> lootCrates = new ArrayList<>();

    public LootCrate(ConfigurationSection lootTableConfig){
        this.id = lootTableConfig.getName();
        this.blockMaterial = Material.getMaterial(lootTableConfig.getString("block", "MAGENTA_GLAZED_TERRACOTTA"));

        if (lootTableConfig.contains("loot-id")) {
            this.lootTableId = lootTableConfig.getString("loot-id");
            this.lootTable = new LootTableManager(this.lootTableId);
        } else {
            DebugUtil.warning("LootCrate constructor: No loot table id provided for '" + this.id + "'");
            this.lootTableId = "INVALID_ID";
            this.lootTable = new LootTableManager();
        }
    }

    public static void load() {
        YamlConfiguration config = Configs.getConfig("loot-crates");
        if (config == null) {
            DebugUtil.warning("LootCrate.load: loot-crates.yml not found");
            return;
        }
        for (String id : config.getKeys(false))
            lootCrates.add(new LootCrate(Objects.requireNonNull(config.getConfigurationSection(id))));
    }

    public static LootCrate getLootCrate(String id) {
        if (id == null) {
            DebugUtil.warning("LootCrate.getLootCrate: id provided is null");
            return null;
        }
        for (LootCrate lootCrate : lootCrates)
            if (lootCrate.getId().equals(id)) return lootCrate;
        DebugUtil.warning("LootCrate.getLootCrate: loot crate with id '"+id+"' not found.");
        return null;
    }

    public static LootCrate getLootCrate(TileState tileState) {
        DataManager dataManager = new DataManager(tileState);
        if (!dataManager.containsString("type"))
            return null;
        if (!dataManager.getString("type").equals("loot-crate"))
            return null;
        if (!dataManager.containsString("loot-crate-id"))
            return null;
        return getLootCrate(dataManager.getString("loot-crate-id"));
    }

    @Nullable
    public static LootCrate getLootCrate(Block block) {
        if (! (block.getState() instanceof TileState))
            return null;
        return getLootCrate((TileState) block.getState());
    }

    public void create(Location loc) {
        loc.getBlock().setType(this.blockMaterial);

        Block block = loc.getBlock();
        if (!(block.getState() instanceof TileState tileState)) {
            return;
        }

        DataManager data = new DataManager(tileState);
        data.setString("type", "loot-crate");
        data.setString("loot-crate-id", this.getId());
        data.setString("loot-table-id", this.lootTableId);
    }

    public static void onShot(Block block) {
        LootCrate lootCrate = getLootCrate(block);
        if (lootCrate == null) {
            return;
        }
        lootCrate.open(block);
    }

    public void open(Block block) {
        LootTableManager lootTable = this.getLootTable();
        if (lootTable == null) {
            DebugUtil.warning("LootCrateEvent.opened: loot table not found");
            return;
        }

        block.setType(Material.AIR);
        block.getWorld().spawnParticle(Particle.BLOCK_CRACK, block.getLocation().add(.5, .5, .5), 16,
                this.getBlockMaterial().createBlockData());
        lootTable.dropRandomItems(block.getLocation());
    }

    public String getId() { return this.id; }

    public static ArrayList<LootCrate> getLootCrates() {
        return lootCrates;
    }

    @Nullable
    public LootTableManager getLootTable() {
        return lootTable;
    }

    public Material getBlockMaterial() {
        return blockMaterial;
    }

    public String getLootTableId() {
        return lootTableId;
    }
}


        /*ArmorStand as = (ArmorStand) loc.getWorld().spawnEntity(b.getLocation().clone().add(0.5, 1, 0.5), EntityType.ARMOR_STAND);
        as.setVisible(false);
        as.setCustomNameVisible(true);
        as.setCustomName(name);
        as.setGravity(false);
        as.setMarker(true);
        UUID uuid = as.getUniqueId();
        data.set("as-uuid", PersistentDataType.STRING, uuid.toString());
        */
