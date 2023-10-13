package fr.theobosse.shotcave.api.generation.generator;

import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import fr.theobosse.shotcave.game.Game;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.Random;

public interface IDungeonGenerator {

    /////////////////////
    //     GETTERS     //
    /////////////////////

    Random getRandom();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    MazeInfo generate(Game game, int floor, Location location, int size, Vector3i start, Vector offset);
    void spawnRoom(Game game, GenerationRoomType[][] maze, Location loc, int roomPosX, int roomPosZ);
    void spawnWalls(GenerationRoomType[][] maze, Location loc, int i, int j);
    void spawnBarriers(GenerationRoomType[][] maze, Location loc, int i, int j, Material toReplace, Material material);

    void findNewDir(Vector2i mov);
    void findNewBranchDir(Vector2i mov);
    void rotateLeft(Vector2i mov);
    void rotateRight(Vector2i mov);

}
