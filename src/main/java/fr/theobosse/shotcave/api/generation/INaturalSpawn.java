package fr.theobosse.shotcave.api.generation;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import jline.internal.Nullable;
import org.bukkit.Location;

import java.util.ArrayList;

public interface INaturalSpawn {

    /////////////////////
    //     GETTERS     //
    /////////////////////

    ILevel getLevel();
    int getMobSpawnChance();
    int getTotalChance();
    ArrayList<MobSpawn> getMobs();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    IGameEntity spawnMob(@Nullable IGame game, Location baseLoc, int floor, final GenerationRoomType roomType);
    void spawnMobs(IGame game, MazeInfo generation, Location loc);

}
