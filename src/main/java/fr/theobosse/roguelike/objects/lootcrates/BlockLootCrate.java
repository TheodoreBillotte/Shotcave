package fr.theobosse.roguelike.objects.lootcrates;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.sound.SoundPlayer;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlockLootCrate extends LootCrate {
    public BlockLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    public void open(Block block, LivingEntity opener) {
        LootTableManager lootTable = this.getLootTable();
        if (lootTable == null) {
            DebugUtil.warning("LootCrateEvent.opened: loot table not found (is null). Aborting.");
            return;
        }

        breakBlock(block);
        List<Item> drops = lootTable.dropRandomItems(block.getLocation());
        for (Item drop : drops) {
            drop.setPickupDelay(0);
            drop.setVelocity(new Vector(0, .1, 0));
            Game game = GameManager.getGame(opener);
            if (game != null)
                game.addEntity(drop);
        }
        this.breakSoundPlayer.play(block.getLocation());
    }
}
