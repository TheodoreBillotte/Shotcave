package fr.theobosse.roguelike.generation.generators;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.joml.Vector3i;

public record MazeInfo(Vector3i exit, Vector3i entrance, int treasures, boolean[][] traveledMap, DungeonGenerator.GenerationRoomType[][] maze) {
}
