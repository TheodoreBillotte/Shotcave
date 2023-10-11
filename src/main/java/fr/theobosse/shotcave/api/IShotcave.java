package fr.theobosse.shotcave.api;

import fr.theobosse.shotcave.api.generation.Generator;
import fr.theobosse.shotcave.generation.roomblocks.RoomBlock;
import org.bukkit.command.CommandExecutor;

public interface IShotcave {

    void registerNewCommand(String name, CommandExecutor executor);
    void addGenerator(String name, Class<? extends Generator> generator);
    void registerRoomBlock(RoomBlock roomBlock);

}
