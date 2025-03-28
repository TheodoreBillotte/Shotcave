package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.player.GamePlayerKillGameLivingEntityEvent;
import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class OnKillPlayerModule extends GamePlayerModule {
    private ConfigModuleContainer moduleContainer;

    public OnKillPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onKill(GamePlayerKillGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        ContextVariables contextVariables = new ContextVariables();

        event.getVictim().setEntityVariables(contextVariables, "victim");
        contextVariables.setValue("event_reason", event.getReason().name());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
