package fr.theobosse.shotcave.api.generation;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.game.ILevel;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import jline.internal.Nullable;
import org.bukkit.Location;

public interface INaturalSpawn {

    /////////////////////
    //     GETTERS     //
    /////////////////////

    ILevel getLevel();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    IGameConfigurableEntity spawnMob(@Nullable IGame game, Location baseLoc, int floor, final GenerationRoomType roomType);
    void spawnMobs(IGame game, MazeInfo generation, Location loc);

}
