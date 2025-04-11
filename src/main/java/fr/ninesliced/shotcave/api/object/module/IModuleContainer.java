package fr.ninesliced.shotcave.api.object.module;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public interface IModuleContainer {
    void addModule(GameAction module);

    void loadModules();
    void loadModule(Class<? extends GameAction> clazz);

    boolean hasModule(Class<? extends GameAction> clazz);

    <T extends GameAction> List<T> getModules(Class<T> clazz);
    <T extends UpdateModule> List<T> getUpdateModules(Class<T> clazz);

    List<GameAction> getModules();
    List<UpdateModule> getUpdateModules();

    ConfigurationSection getSection();
}
