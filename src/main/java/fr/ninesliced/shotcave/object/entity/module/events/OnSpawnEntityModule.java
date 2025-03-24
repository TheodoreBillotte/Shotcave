package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class OnSpawnEntityModule extends GameEntityModule {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnSpawnEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        moduleContainer.action(event, variablesPackage);
    }
}
