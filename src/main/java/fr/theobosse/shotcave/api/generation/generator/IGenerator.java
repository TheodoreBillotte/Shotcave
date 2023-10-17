package fr.theobosse.shotcave.api.generation.generator;

import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import org.joml.Vector3i;

import java.util.Random;

public interface IGenerator {

    /**
     * The constructor of the generator must take a DungeonGenerator as parameter:
     * public YourGenerator(DungeonGenerator generator);
     * @param generator The generator
     */

    /**
     * Generates a level layout and returns the exit
     * @param maze The grid to write the maze on
     * @param start The start cell
     * @param random The random used to generate the maze (maybe seeded)
     * @return The exit cell
     */
    MazeInfo generateMaze(GenerationRoomType[][] maze, Vector3i start, Random random);

}
