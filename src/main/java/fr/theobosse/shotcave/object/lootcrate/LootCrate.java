package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

public abstract class LootCrate implements ILootCrate {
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

    public abstract void open(Block block, IGameEntity opener);

    public void create(IGame game, Location loc) {
        Block block = loc.getBlock();

        block.setType(this.blockMaterial);
        game.registerLootCrate(this, block);
    }

    protected void breakBlock(IGame game, Block block) {
        game.removeLootCrate(block);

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
