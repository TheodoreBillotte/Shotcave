package fr.ninesliced.shotcave.object.module.branches.loops;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class ForAllPlayersModule extends GameAction {
    private ConfigModuleContainer container;

    public ForAllPlayersModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.container = new ConfigModuleContainer(getSection(), "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        event.getGame().getAlivePlayers().forEach(player -> {
            ContextVariables playerVariables = new ContextVariables();
            player.setVariables(playerVariables, "target");

            variablesPackage.pushLocalVariable(playerVariables);
            container.action(event, variablesPackage, object);
            variablesPackage.popLocalVariable();
        });
    }
}
