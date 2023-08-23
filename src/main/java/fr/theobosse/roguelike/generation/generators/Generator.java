package fr.theobosse.roguelike.generation.generators;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.joml.Vector3i;

public interface Generator {

  /**
   * Generates a level layout and returns the exit
   * @param maze The grid to write the maze on
   * @param start The start cell
   * @return The exit cell
   */
  Vector3i generateMaze(DungeonGenerator.GenerationRoomType[][] maze,
                        Vector3i start);
}
