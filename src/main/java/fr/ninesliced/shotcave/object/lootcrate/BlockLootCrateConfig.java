package fr.ninesliced.shotcave.object.lootcrate;

import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;

import java.util.List;

public class BlockLootCrateConfig extends LootCrateConfig {
    public BlockLootCrateConfig(ConfigurationSection lootTableConfig) {
        super(lootTableConfig);
    }

    @Override
    public void open(ILootCrate lootcrate, IGameEntity opener, double damage, GameLootCrateOpenEvent.Cause cause, IWeaponObject weapon) {
//        LootTableContainer lootTable = this.getLootTable();
//        if (lootTable == null) {
//            LoggerUtil.warning("LootCrateEvent.opened: loot table '" + getLootTableId() + "' not found (is null). Aborting.");
//            return;
//        }
//
//        breakBlock(opener.getGame(), lootcrate);
//        List<IGameEntity> drops = lootTable.dropRandomItems(opener.getGame(), lootcrate.getLocation().add(.5, .5, .5), true);
//        for (IGameEntity drop : drops) {
//            ((Item) drop.getEntity()).setPickupDelay(0);
//            opener.getGame().addEntity(drop);
//        }
//        this.breakSoundPlayer.play(lootcrate.getLocation());
    }
}
