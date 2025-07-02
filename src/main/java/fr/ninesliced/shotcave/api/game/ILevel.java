package fr.ninesliced.shotcave.api.game;

import fr.ninesliced.shotcave.api.generation.ILevelFloor;
import fr.ninesliced.shotcave.api.generation.INaturalSpawn;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.WallPattern;
import fr.ninesliced.shotcave.api.generation.generator.IDungeonGenerator;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import org.bukkit.Location;
import org.bukkit.Material;
import org.joml.Vector3i;

import java.util.List;
import java.util.Random;

public interface ILevel {

    /////////////////////
    //     GETTERS     //
    /////////////////////

    String getName();
    String getWorldNameId();
    String getWorldName();
    String getWorldLevelName();

    IDungeonGenerator getGenerator();
    INaturalSpawn getNaturalSpawn();
    List<IMobConfig> getBosses();
    Material[] getDungeonBlocks();
    List<IRoom>[] getRooms();
    WallPattern getWallPattern();

    List<ILevelFloor> getFloors();

    long getWorldTime();
    double getEndKillPercentage();
    int getMobSpawnProtection();
    boolean isBranchImportant();

    MazeInfo getMazeInfo();
    void setMazeInfo(MazeInfo mazeInfo);


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    Material getWallDungeonBlock(Vector3i globalPos, Vector3i relativePos, Random random);
    Material getWallDungeonBlock(Location loc, Vector3i pos, Random random);
}
