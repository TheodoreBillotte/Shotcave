package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

public class IfEntityModule extends GameAction {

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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (condition.get(variablesPackage)) {
            thenContainer.action(event, variablesPackage, object);
        } else {
            elseContainer.action(event, variablesPackage, object);
        }
    }
}
