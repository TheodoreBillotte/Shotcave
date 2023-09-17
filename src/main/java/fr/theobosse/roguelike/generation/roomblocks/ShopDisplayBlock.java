package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.joml.Vector3i;

public class ShopDisplayBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "shopdisplay";
    }

    @Override
    public void spawnBlock(Game game, Level level, Location loc, String data, Vector3i pos) {
        String[] split = data.split(",");

        String lootTableId = split[0];
        int price = 30;

        if (split.length > 1) {
            try {
                price = Integer.parseInt(split[1]);
            } catch (NumberFormatException ignored) {
                DebugUtil.warning("ShopDisplayBlock.spawnBlock: failed to parse price: " + split[1]);
            }
        }

        loc.getBlock().setType(Material.AIR);
        LootTableManager lootTable = new LootTableManager(lootTableId);
        if (lootTable.getRandomItems().isEmpty()) {
            DebugUtil.warning("ShopDisplayBlock.spawnBlock: failed to get random items from loot table: " + lootTableId);
            return;
        }
        game.addPendingShopDisplay(level, new Game.PendingShopDisplay(loc.clone().add(.5, 0, .5), lootTable.getRandomItems().get(0), price));
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof Chest chest))
            return null;
        DataManager dataManager = new DataManager(chest);
        return dataManager.getString("shopdisplay");
    }
}
