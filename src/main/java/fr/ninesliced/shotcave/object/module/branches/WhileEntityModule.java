package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

public class WhileEntityModule extends GameAction {

    private ConfigModuleContainer container;
    private BooleanResult condition;

    public WhileEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.container = new ConfigModuleContainer(section.getConfigurationSection(), "modules");
        this.condition = section.getBoolean("condition");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        while (condition.get(variablesPackage)) {
            container.action(event, variablesPackage, object);
        }
    }
}
