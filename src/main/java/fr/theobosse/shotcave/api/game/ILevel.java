package fr.theobosse.shotcave.api.game;

import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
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
    String getGeneratorType();
    String getWorldNameId();
    String getWorldName();
    String getWorldLevelName();

    IDungeonGenerator getGenerator();
    INaturalSpawn getNaturalSpawn();
    IMobConfig getBoss();
    Material[] getDungeonBlocks();
    List<IRoom>[] getRooms();
    WallPattern getWallPattern();

    int getMainRotationChance();
    int getDungeonRooms();
    int getBranchSpawnChance();
    int getBranchRotationChance();
    int getTreasureSpawnChance();
    int getBranchSize();
    int getRoomSize();
    int getRoomHeight();
    int getFloors();
    int getBranchWidth();
    int getMainWidth();
    int getPathWidth(boolean isMain);

    long getWorldTime();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    Material getWallDungeonBlock(Vector3i globalPos, Vector3i relativePos, Random random);
    Material getWallDungeonBlock(Location loc, Vector3i pos, Random random);

}
