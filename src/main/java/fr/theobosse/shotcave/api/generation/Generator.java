package fr.theobosse.shotcave.api.generation;

import fr.theobosse.shotcave.generation.DungeonGenerator;
import fr.theobosse.shotcave.generation.generators.MazeInfo;
import org.joml.Vector3i;

import java.util.Random;

public interface Generator {

    /**
     * Generates a level layout and returns the exit
     * @param maze The grid to write the maze on
     * @param start The start cell
     * @return The exit cell
     */
    MazeInfo generateMaze(DungeonGenerator.GenerationRoomType[][] maze, Vector3i start, Random random);

}
