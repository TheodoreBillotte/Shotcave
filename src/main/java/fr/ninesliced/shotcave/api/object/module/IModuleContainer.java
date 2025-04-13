package fr.ninesliced.shotcave.api.object.module;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public interface IModuleContainer {
    void addModule(IGameAction module);

    void loadModules();
    void loadModule(Class<? extends IGameAction> clazz);

    boolean hasModule(Class<? extends IGameAction> clazz);

    <T extends IGameAction> List<T> getModules(Class<T> clazz);
    <T extends IUpdateModule> List<T> getUpdateModules(Class<T> clazz);

    List<IGameAction> getModules();
    List<IUpdateModule> getUpdateModules();

    ConfigurationSection getSection();
}
