package fr.ninesliced.shotcave.object.entity.module.branches.loops;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEnemy;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class ForAllEnemiesEntityModule extends GameEntityModule {
    private ConfigModuleContainer container;

    public ForAllEnemiesEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.container = new ConfigModuleContainer(getSection());
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        event.getGame().getEntities().forEach(entity -> {
            if (!(entity instanceof IGameEnemy enemy)) return;
            ContextVariables playerVariables = new ContextVariables();
            enemy.setEntityVariables(playerVariables, "target");

            variablesPackage.pushLocalVariable(playerVariables);
            container.action(event, variablesPackage);
            variablesPackage.popLocalVariable();
        });
    }
}
