package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

import java.util.List;

public class BlockLootCrate extends LootCrate {
    public BlockLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    public void open(Block block, LivingEntity opener) { // TODO make opener nullable
        LootTableContainer lootTable = this.getLootTable();
        if (lootTable == null) {
            LoggerUtil.warning("LootCrateEvent.opened: loot table not found (is null). Aborting.");
            return;
        }

        IGame game = ShotcaveGameManager.getGameStatic(opener);
        if (game == null)
            return;

        breakBlock(block);
        List<Item> drops = lootTable.dropRandomItems(game, block.getLocation(), true);
        for (Item drop : drops) {
            drop.setPickupDelay(0);
//            drop.setVelocity(new Vector(0, .1, 0));
            game.addEntity(drop);
        }
        this.breakSoundPlayer.play(block.getLocation());
    }
}
