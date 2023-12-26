package fr.theobosse.shotcave.object.entity.module.events;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnDeathEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;

    public OnDeathEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        moduleContainer = new ModuleContainer(section);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity()), variablesPackage));
    }
}
