package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.player.GamePlayerOpenLootCrateEvent;
import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class OnOpenCratePlayerModule extends GamePlayerModule {
    private ConfigModuleContainer moduleContainer;

    public OnOpenCratePlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection());
    }

    @Override
    public void onOpenCrate(GamePlayerOpenLootCrateEvent event, VariablesPackage variablesPackage) {
        ContextVariables contextVariables = new ContextVariables();

        contextVariables.setValue("event_crate_id", event.getLootCrate().getConfig().getId());
        contextVariables.setValue("event_loot_table_id", event.getLootCrate().getConfig().getLootTableId());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
