package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerReviveEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnRevivePlayerModule extends GameAction {
    private ConfigModuleContainer moduleContainer;

    public OnRevivePlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-revive") ? "" : "on-revive";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerReviveEvent reviveEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        reviveEvent.getAlly().setVariables(contextVariables, "ally");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
