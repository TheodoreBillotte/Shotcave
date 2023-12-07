package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.generation.ILevelFloor;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.generation.INaturalSpawn;
import fr.theobosse.shotcave.api.generation.WallPattern;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.rooms.IRoom;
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


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    Material getWallDungeonBlock(Vector3i globalPos, Vector3i relativePos, Random random);
    Material getWallDungeonBlock(Location loc, Vector3i pos, Random random);

}
