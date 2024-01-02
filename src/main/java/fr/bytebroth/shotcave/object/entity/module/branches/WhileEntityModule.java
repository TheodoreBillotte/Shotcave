package fr.bytebroth.shotcave.object.entity.module.branches;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.BooleanResult;

public class WhileEntityModule extends GameEntityModule {

    private ModuleContainer container;
    private BooleanResult condition;

    public WhileEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.container = new ModuleContainer(section.getConfigurationSection());
        this.condition = section.getBoolean("condition");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        while (condition.get(variablesPackage)) {
            container.action(event, variablesPackage);
        }
    }
}
