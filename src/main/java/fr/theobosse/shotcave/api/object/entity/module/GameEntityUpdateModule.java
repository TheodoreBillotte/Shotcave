package fr.theobosse.shotcave.api.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import org.bukkit.configuration.ConfigurationSection;

public abstract class GameEntityUpdateModule extends GameEntityModule {
    public GameEntityUpdateModule(ConfigurationSection section) {
        super(section);
    }

    public void onUpdate(IGameEntity gameEntity) {}
}
