package fr.ninesliced.shotcave.object.module.branches.loops;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEnemy;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class ForAllEnemiesModule extends GameAction {
    private ConfigModuleContainer container;

    public ForAllEnemiesModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.container = new ConfigModuleContainer(getSection().getConfigurationSection(), "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        event.getGame().getEntities().forEach(entity -> {
            if (!(entity instanceof IGameEnemy enemy))
                return;

            ContextVariables playerVariables = new ContextVariables();
            enemy.setVariables(playerVariables, "target");

            variablesPackage.pushLocalVariable(playerVariables);
            container.action(event, variablesPackage, object);
            variablesPackage.popLocalVariable();
        });
    }
}
