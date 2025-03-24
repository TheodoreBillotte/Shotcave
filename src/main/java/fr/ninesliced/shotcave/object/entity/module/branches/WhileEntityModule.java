package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

public class WhileEntityModule extends GameEntityModule {

    private ConfigModuleContainer container;
    private BooleanResult condition;

    public WhileEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.container = new ConfigModuleContainer(section.getConfigurationSection());
        this.condition = section.getBoolean("condition");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        while (condition.get(variablesPackage)) {
            container.action(event, variablesPackage);
        }
    }
}
