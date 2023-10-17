package fr.theobosse.shotcave.api.generation.rooms.room_block;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.joml.Vector3i;

public class MinecraftBlock implements IRoomBlock {

    @Override
    public String getNamespace() {
        return "minecraft";
    }

    @Override
    public void spawnBlock(IGame game, ILevel level, Location loc, String data, Vector3i pos) {
        try {
            BlockData blockData = Bukkit.createBlockData("minecraft:" + data);
            if (isPatternBlock(blockData)) {
                loc.getBlock().setType(level.getWallDungeonBlock(loc, pos, game.getRandom()), false);
            } else {
                loc.getBlock().setBlockData(blockData, false);
            }
        } catch (Exception e) {
            e.fillInStackTrace();
        }
    }

    private boolean isPatternBlock(BlockData blockData) {
        return blockData.getMaterial().equals(Material.SPONGE) ||
                blockData.getMaterial().equals(Material.WET_SPONGE) ||
                blockData.getMaterial().equals(Material.MYCELIUM);
    }

    @Override
    public String getData(Block block) {
        return block.getBlockData().getAsString(true).replace("minecraft:", "");
    }
}
