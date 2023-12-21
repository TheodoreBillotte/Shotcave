package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import org.bukkit.configuration.ConfigurationSection;

public class OnDeathEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;

    public OnDeathEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        moduleContainer = new ModuleContainer(section);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity())));
    }
}
