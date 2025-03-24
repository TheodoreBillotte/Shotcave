package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.object.entity.module.GameAction;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public interface IGameModuleManager {

    List<String> getModuleNames();
    GameAction getModule(String name, ConfigurationSection config);
    boolean hasModule(String name);

    void addModule(String name, Class<? extends GameAction> module);
    void removeModule(String name);
}
