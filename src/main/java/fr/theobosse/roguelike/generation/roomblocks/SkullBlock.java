package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.SkullCreator;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.block.data.Rotatable;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.joml.Vector3i;

import java.net.URL;

public class SkullBlock implements RoomBlock {
    @Override
    public String getNamespace() {
        return "skull";
    }

    @Override
    public void spawnBlock(DungeonGenerator generator, Location loc, String data, Vector3i pos) {
        String[] split = data.split(";");
        Block block = loc.getBlock();
        block.setType(split[0].equals("skull") ? Material.PLAYER_HEAD : Material.PLAYER_WALL_HEAD);
        Rotatable rotatable = (Rotatable) block.getBlockData();
        rotatable.setRotation(BlockFace.valueOf(split[1]));
        block.setBlockData(rotatable);
        if (split.length == 2)
            return;

        SkullCreator.blockWithUrl(block, "http://textures.minecraft.net/texture/" + split[2]);
    }

    @Override
    public String getData(Block block) {
        if (!(block.getState() instanceof Skull skull))
            return null;
        if (!block.getType().equals(Material.PLAYER_HEAD) && !block.getType().equals(Material.PLAYER_WALL_HEAD))
            return null;

        String type = block.getType().equals(Material.PLAYER_HEAD) ? "skull" : "wall";
        Rotatable rotatable = (Rotatable) skull.getBlockData();
        String rotation = rotatable.getRotation().name();

        PlayerProfile profile = skull.getOwnerProfile();
        if (profile == null)
            return type + ";" + rotation;

        URL url = profile.getTextures().getSkin();
        if (url == null)
            return type + ";" + rotation;
        String[] urlSplit = url.toString().split("/");
        return type + ";" + rotation + ";" + urlSplit[urlSplit.length - 1];
    }
}
