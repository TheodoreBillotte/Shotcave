package fr.bytebroth.shotcave.object.entity.module.branches.loops;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.ContextVariables;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.DoubleResult;

public class ForNearbyEntitiesEntityModule extends GameEntityModule {
    private DoubleResult range;
    private ModuleContainer container;

    public ForNearbyEntitiesEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getDouble("range", 0);
        this.container = new ModuleContainer(getSection(), "range");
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
