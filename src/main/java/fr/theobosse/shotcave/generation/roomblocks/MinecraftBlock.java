package fr.theobosse.shotcave.generation.roomblocks;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.tools.LoggerUtil;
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
            if (isWallBlock(blockData)) {
                loc.getBlock().setType(level.getWallDungeonBlock(loc, pos, game.getRandom()), false);
            } else {
                loc.getBlock().setBlockData(blockData, false);
            }
        } catch (Exception e) {
            LoggerUtil.warning("MinecraftBlock.spawnBlock: Can't spawn block " + data + "!");
            e.fillInStackTrace();
        }
    }

    private boolean isWallBlock(BlockData blockData) {
        return blockData.getMaterial().equals(Material.SPONGE) ||
                blockData.getMaterial().equals(Material.WET_SPONGE) ||
                blockData.getMaterial().equals(Material.MYCELIUM);
    }

    @Override
    public String getData(Block block) {
        return block.getBlockData().getAsString(true).replace("minecraft:", "");
    }
}
