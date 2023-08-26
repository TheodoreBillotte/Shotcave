package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.Level;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.joml.Vector3i;

import java.util.Random;

public interface RoomBlock {

    String getNamespace();

    void spawnBlock(Level level, Location loc, String data, Vector3i pos, Random random);

    String getData(Block block);

}
