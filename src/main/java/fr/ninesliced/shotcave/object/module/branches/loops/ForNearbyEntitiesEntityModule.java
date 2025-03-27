package fr.ninesliced.shotcave.object.module.branches.loops;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class ForNearbyEntitiesEntityModule extends GameEntityModule {
    private DoubleResult range;
    private ConfigModuleContainer container;

    public ForNearbyEntitiesEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getDouble("range", 0);
        this.container = new ConfigModuleContainer(getSection(), "range");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        double range = this.range.get(variablesPackage);
        GameUtil.getNearbyEntities(event.getGameEntity().getEntity(), range).forEach(entity -> {
            ContextVariables entityVariables = new ContextVariables();
            entity.setEntityVariables(entityVariables, "target");

            variablesPackage.pushLocalVariable(entityVariables);
            container.action(event, variablesPackage);
            variablesPackage.popLocalVariable();
        });
    }
}
