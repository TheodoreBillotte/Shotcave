package fr.theobosse.roguelike.generation.roomblocks;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.joml.Vector3i;

public interface RoomBlock {

  String getNamespace();

  void spawnBlock(DungeonGenerator generator, Location loc, String data,
                  Vector3i pos);

  String getData(Block block);
}
