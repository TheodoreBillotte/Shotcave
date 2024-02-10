package fr.bytebroth.shotcave.object.entity.module.branches.loops;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameAlly;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.module.tools.ModuleContainer;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.ContextVariables;
import fr.bytebroth.shotcave.variables.VariablesPackage;

public class ForAllAlliesEntityModule extends GameEntityModule {
    private ModuleContainer container;

    public ForAllAlliesEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.container = new ModuleContainer(getSection());
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        event.getGame().getEntities().forEach(entity -> {
            if (!(entity instanceof IGameAlly ally)) return;
            ContextVariables playerVariables = new ContextVariables();
            ally.setEntityVariables(playerVariables, "target");

            variablesPackage.pushLocalVariable(playerVariables);
            container.action(event, variablesPackage);
            variablesPackage.popLocalVariable();
        });
    }
}
