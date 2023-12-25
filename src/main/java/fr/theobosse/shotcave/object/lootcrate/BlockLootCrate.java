package fr.theobosse.shotcave.object.lootcrate;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;

import java.util.List;

public class BlockLootCrate extends LootCrate {
    public BlockLootCrate(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    public void open(Block block, IGameEntity opener) {
        LootTableContainer lootTable = this.getLootTable();
        if (lootTable == null) {
            LoggerUtil.warning("LootCrateEvent.opened: loot table '" + getLootTableId() + "' not found (is null). Aborting.");
            return;
        }

        breakBlock(opener.getGame(), block);
        List<IGameEntity> drops = lootTable.dropRandomItems(opener.getGame(), block.getLocation().add(.5, .5, .5), true);
        for (IGameEntity drop : drops) {
            ((Item) drop.getEntity()).setPickupDelay(0);
            opener.getGame().addEntity(drop);
        }
        this.breakSoundPlayer.play(block.getLocation());
    }
}
