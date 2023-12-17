package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import org.bukkit.configuration.ConfigurationSection;

public class RemoveEntityModule extends GameEntityModule {
    private boolean remove;

    public RemoveEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        this.remove = section.getBoolean("remove", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (!remove)
            return;

        event.getGameEntity().remove();
    }
}
