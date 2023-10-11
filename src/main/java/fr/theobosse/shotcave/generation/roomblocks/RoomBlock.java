package fr.theobosse.shotcave.generation.roomblocks;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.generation.Level;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.joml.Vector3i;

public interface RoomBlock {

    String getNamespace();

    void spawnBlock(IGame game, Level level, Location loc, String data, Vector3i pos);

    String getData(Block block);

}
