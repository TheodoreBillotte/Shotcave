package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public class MinecraftBlock implements RoomBlock {

    @Override
    public String getNamespace() {
        return "minecraft";
    }

    @Override
    public void spawnBlock(DungeonGenerator generator, Location loc, String data) {
        try {
            BlockData blockData = Bukkit.createBlockData("minecraft:" + data);
            if (blockData.getMaterial().equals(Material.SPONGE) || blockData.getMaterial().equals(Material.WET_SPONGE)) {
                loc.getBlock().setType(generator.getRandomDungeonBlock(loc), false);
            } else {
                loc.getBlock().setBlockData(blockData, false);
            }
        } catch (Exception e) {
            DebugUtil.warning("MinecraftBlock.spawnBlock: Can't spawn block " + data + "!");
        }
    }

    @Override
    public String getData(Block block) {
        return block.getBlockData().getAsString(true).replace("minecraft:", "");
    }
}
