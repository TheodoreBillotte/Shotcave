package fr.bytebroth.shotcave.object.entity.module.events;

import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.BooleanResult;
import fr.bytebroth.shotcave.variables.types.DoubleResult;

public class OnSpawnEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnSpawnEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        moduleContainer.action(event, variablesPackage);
    }
}
