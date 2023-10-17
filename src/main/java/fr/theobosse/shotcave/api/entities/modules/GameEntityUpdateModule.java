package fr.theobosse.shotcave.api.entities.modules;

import org.bukkit.configuration.ConfigurationSection;

public abstract class GameEntityUpdateModule extends GameEntityModule {
    public GameEntityUpdateModule(ConfigurationSection section) {
        super(section);
    }

    public void onUpdateAsync(int deltaTimeTicks) {}

}
