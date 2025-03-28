package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.player.GamePlayerFaintEvent;
import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class OnFaintPlayerModule extends GamePlayerModule {
    private ConfigModuleContainer moduleContainer;

    public OnFaintPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onFaint(GamePlayerFaintEvent event, VariablesPackage variablesPackage) {
        moduleContainer.action(event, variablesPackage);
    }
}
