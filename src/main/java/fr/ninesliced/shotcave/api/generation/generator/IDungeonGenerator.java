package fr.ninesliced.shotcave.api.generation.generator;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.generation.BossRoomInfo;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.rooms.GenerationRoomType;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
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
    ILevel getLevel();

    String getGeneratorType();
    int getDungeonRooms();
    int getRoomSize();
    int getRoomHeight();
    int getMainWidth();
    int getMainRotationChance();
    int getBranchSpawnChance();
    int getBranchWidth();
    int getPathWidth(boolean isBranch);
    int getBranchRotationChance();
    int getBranchSize();
    int getTreasureSpawnChance();
    int getBranchDepth();
    boolean isBranchCollision();
    boolean isMainCollision();
    int getBossRoomSize();
    int getBossEntryOffset();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    MazeInfo generate(IGame game, int floor, Location location, int size, Vector3i start, Vector offset);
    void spawnRoom(IGame game, IRoom room, int rotation, Location loc, int roomPosX, int roomPosZ);
    void spawnRoom(IGame game, GenerationRoomType[][] maze, Location loc, int roomPosX, int roomPosZ);
    void spawnBossRoom(IGame game, BossRoomInfo bossRoomInfo, Location dungeonSpawnLoc, boolean open);
    void spawnWalls(GenerationRoomType[][] maze, Location loc, int i, int j);
    void spawnBarriers(GenerationRoomType[][] maze, Location loc, int i, int j, Material toReplace, Material material);

    void clean(IGame game, Location location, Vector offset);
    default void clean(IGame game, Location location, Vector offset, GenerationRoomType[][] maze) {
        clean(game, location, offset);
    }
    void cleanRoom(IRoom room, Location location, Vector2i pos);

    void findNewDir(Vector2i mov);
    void findNewBranchDir(Vector2i mov);
    void rotateLeft(Vector2i mov);
    void rotateRight(Vector2i mov);
    void printMaze(GenerationRoomType[][] maze);

}
