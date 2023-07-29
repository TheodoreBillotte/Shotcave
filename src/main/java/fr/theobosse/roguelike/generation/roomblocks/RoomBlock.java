package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.bukkit.Location;
import org.bukkit.block.Block;

public interface RoomBlock {

    String getNamespace();

    void spawnBlock(DungeonGenerator generator, Location loc, String data);

    String getData(Block block);

}
