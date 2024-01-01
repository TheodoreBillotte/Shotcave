package fr.theobosse.shotcave.object.entity.module.branches;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;

public class IfEntityModule extends GameEntityModule {

    private ModuleContainer thenContainer;
    private ModuleContainer elseContainer;
    private BooleanResult condition;

    public IfEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.thenContainer = new ModuleContainer(section.getConfigurationSection().getConfigurationSection("then"));
        this.elseContainer = new ModuleContainer(section.getConfigurationSection().getConfigurationSection("else"));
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
