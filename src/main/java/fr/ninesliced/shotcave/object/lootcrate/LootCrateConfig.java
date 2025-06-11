package fr.ninesliced.shotcave.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LootCrateConfig extends ModuleContainer implements ILootCrateConfig {
    private final String id;
    private final String lootTableId;
    private final Material blockMaterial;
    private final LootTableContainer lootTable;
    protected final SoundPlayer breakSoundPlayer;
    private final ConfigurationSection section;

    public LootCrateConfig(ConfigurationSection section) {
        this.id = section.getName();
        this.blockMaterial = Material.getMaterial(section.getString("block", "MAGENTA_GLAZED_TERRACOTTA"));
        this.section = section;

        if (section.contains("loot-id")) {
            this.lootTableId = section.getString("loot-id");
            this.lootTable = new LootTableContainer(this.lootTableId);
        } else {
            LoggerUtil.warning("LootCrate constructor: No loot table id provided for '" + this.id + "'");
            this.lootTableId = "INVALID_ID";
            this.lootTable = new LootTableContainer();
        }

        if (section.contains("sound.break")) {
            this.breakSoundPlayer = new SoundPlayer(section.getConfigurationSection("sound.break"));
        } else {
            this.breakSoundPlayer = new SoundPlayer(Sound.BLOCK_GLASS_BREAK, 0.8f, 0.5f, 0.1f);
        }
    }

    public void open(ILootCrate lootcrate, IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon) {
        GameLootCrateOpenEvent event = new GameLootCrateOpenEvent(opener.getGame(), lootcrate, opener, damage, cause, weapon);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled())
            return;

        Block lootBlock = lootcrate.getBlock();
        breakBlock(opener.getGame(), lootBlock);
        this.breakSoundPlayer.play(lootBlock.getLocation());

        if (!event.shouldLoot())
            return;

        LootTableContainer lootTable = this.getLootTable();
        if (lootTable == null) {
            LoggerUtil.warning("LootCrateEvent.opened: loot table '" + getLootTableId() + "' not found (is null). Aborting.");
            return;
        }

        List<IGameEntity> drops = lootTable.dropRandomItems(opener.getGame(), lootBlock.getLocation().add(.5, .5, .5), true);
        for (IGameEntity drop : drops) {
            ((Item) drop.getEntity()).setPickupDelay(0);
            opener.getGame().addEntity(drop);
        }

    }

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

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
