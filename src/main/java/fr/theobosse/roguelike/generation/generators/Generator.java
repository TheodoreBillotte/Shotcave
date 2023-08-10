package fr.theobosse.roguelike.generation.generators;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.joml.Vector3i;

public interface Generator {

    Vector3i generateMaze(DungeonGenerator.GenerationRoomType[][] maze, Vector3i start);

}
