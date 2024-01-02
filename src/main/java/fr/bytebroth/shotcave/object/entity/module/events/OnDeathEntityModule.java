package fr.bytebroth.shotcave.object.entity.module.events;

import fr.bytebroth.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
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
        moduleContainer.action(event, variablesPackage);
    }
}
