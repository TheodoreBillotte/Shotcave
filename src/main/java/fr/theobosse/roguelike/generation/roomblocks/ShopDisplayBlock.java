package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.ShopDisplay;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.EntityType;
import org.joml.Vector3i;

import java.util.Random;

public class ShopDisplayBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "shopdisplay";
    }

    @Override
    public void spawnBlock(Level level, Location loc, String data, Vector3i pos, Random random) {
        LootTableManager lootTable = new LootTableManager(data);
        ShopDisplay.spawn(loc, lootTable.getRandomItems().get(0), 30);
    }

    @Override
    public String getData(Block block) {
        if (!(block instanceof Sign sign))
            return null;
        return sign.getSide(Side.FRONT).getLine(0);
    }
}
