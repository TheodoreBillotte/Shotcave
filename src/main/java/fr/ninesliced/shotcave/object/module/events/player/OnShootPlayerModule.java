package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.player.GamePlayerShootEvent;
import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class OnShootPlayerModule extends GamePlayerModule {
    private ConfigModuleContainer moduleContainer;

    public OnShootPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onShoot(GamePlayerShootEvent event, VariablesPackage variablesPackage) {
        ContextVariables contextVariables = new ContextVariables();

        contextVariables.setValue("event_gun_id", event.getGun().getId());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
