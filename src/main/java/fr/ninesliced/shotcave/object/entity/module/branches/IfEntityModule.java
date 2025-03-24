package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

public class IfEntityModule extends GameEntityModule {

    private ConfigModuleContainer thenContainer;
    private ConfigModuleContainer elseContainer;
    private BooleanResult condition;

    public IfEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.thenContainer = new ConfigModuleContainer(section.getConfigurationSection().getConfigurationSection("then"));
        this.elseContainer = new ConfigModuleContainer(section.getConfigurationSection().getConfigurationSection("else"));
        this.condition = section.getBoolean("condition");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (condition.get(variablesPackage)) {
            thenContainer.action(event, variablesPackage);
        } else {
            elseContainer.action(event, variablesPackage);
        }
    }
}
