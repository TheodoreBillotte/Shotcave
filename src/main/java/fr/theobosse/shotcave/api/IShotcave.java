package fr.theobosse.shotcave.api;

import fr.theobosse.shotcave.api.generation.generator.IGenerator;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.Plugin;

public interface IShotcave extends Plugin {

    void registerNewCommand(String name, CommandExecutor executor);
    void addGenerator(String name, Class<? extends IGenerator> generator);
    void registerRoomBlock(IRoomBlock roomBlock);

}
