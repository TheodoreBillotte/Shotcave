package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnDeathEntityModule extends GameEntityModule {
    private ConfigModuleContainer moduleContainer;

    public OnDeathEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        moduleContainer = new ConfigModuleContainer(section);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        moduleContainer.action(event, variablesPackage);
    }
}
