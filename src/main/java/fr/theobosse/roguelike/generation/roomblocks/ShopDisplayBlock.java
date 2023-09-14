package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.tools.DataManager;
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
        loc.getBlock().setType(Material.AIR);
        LootTableManager lootTable = new LootTableManager(data);
        game.addPendingShopDisplay(level, new Game.PendingShopDisplay(loc.clone().add(.5, 0, .5), lootTable.getRandomItems().get(0), 30));
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof Chest chest))
            return null;
        DataManager dataManager = new DataManager(chest);
        return dataManager.getString("shopdisplay");
    }
}
