package fr.ninesliced.shotcave.api;

import fr.ninesliced.shotcave.api.generation.generator.Generator;
import fr.ninesliced.shotcave.api.generation.rooms.IRoomBlock;
import fr.ninesliced.shotcave.api.manager.*;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.Plugin;

public interface IShotcave extends Plugin {
    void registerNewCommand(String name, CommandExecutor executor);
    void addGenerator(String name, Class<? extends Generator> generator);
    void registerRoomBlock(IRoomBlock roomBlock);

    IChemistryManager getChemistryManager();
    IEntityManager getEntityManager();
    IGameEntityModuleManager getGameEntityModuleManager();
    IGameManager getGameManager();
    IGeneratorManager getGeneratorManager();
    IMobConfigManager getMobConfigManager();
    IRoomBlockManager getRoomBlockManager();
    IWeaponConfigManager getWeaponConfigManager();
}
