package fr.ninesliced.shotcave.generation.roomblock;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.game.PendingShopDisplay;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.joml.Vector3i;

public class ShopDisplayBlock implements IRoomBlock {

    @Override
    public String getNamespace() {
        return "shopdisplay";
    }

    @Override
    public void spawnBlock(IGame game, ILevel level, Location loc, String data, Vector3i pos) {
        String[] split = data.split(",");

        String lootTableId = split[0];
        int price = 30;

        if (split.length > 1) {
            try {
                price = Integer.parseInt(split[1]);
            } catch (NumberFormatException ignored) {
                LoggerUtil.warning("ShopDisplayBlock.spawnBlock: failed to parse price: " + split[1]);
            }
        }

        loc.getBlock().setType(Material.AIR);
        LootTableContainer lootTable = new LootTableContainer(lootTableId);
        if (lootTable.getRandomItems(game).isEmpty()) {
            LoggerUtil.warning("ShopDisplayBlock.spawnBlock: failed to get random items from loot table: " + lootTableId);
            return;
        }
        game.addPendingShopDisplay(level, new PendingShopDisplay(loc.clone().add(.5, 0, .5), lootTable, price));
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof Chest chest))
            return null;
        DataContainer dataContainer = new DataContainer(chest);
        return dataContainer.getString("shopdisplay");
    }
}
