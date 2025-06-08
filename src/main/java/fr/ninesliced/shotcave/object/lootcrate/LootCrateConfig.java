package fr.ninesliced.shotcave.object.lootcrate;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

public abstract class LootCrateConfig implements ILootCrateConfig {
    private final String id;
    private final String lootTableId;
    private final Material blockMaterial;
    private final LootTableContainer lootTable;
    protected final SoundPlayer breakSoundPlayer;

    public LootCrateConfig(ConfigurationSection lootTableConfig) {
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
            this.breakSoundPlayer = new SoundPlayer(Sound.BLOCK_GLASS_BREAK, 0.8f, 0.5f, 0.1f);
        }
    }

    public abstract void open(Block block, IGameEntity opener);

    public void create(IGame game, Location loc, ILevel level) {
        Block block = loc.getBlock();

        block.setType(this.blockMaterial);
        game.registerLootCrate(new LootCrate(game, this, block, level), block, level);
    }

    protected void breakBlock(IGame game, Block block) {
        game.removeLootCrate(block);

        block.setType(Material.AIR);
        block.getWorld().spawnParticle(Particle.FALLING_DUST, block.getLocation().add(.5, .5, .5), 64, .5, .5, .5,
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
