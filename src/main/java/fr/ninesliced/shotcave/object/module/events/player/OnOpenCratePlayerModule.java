package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerOpenLootCrateEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class OnOpenCratePlayerModule extends GameAction {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerOpenLootCrateEvent crateEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();

        contextVariables.setString("event_crate_id", crateEvent.getLootCrate().getConfig().getId());
        contextVariables.setString("event_loot_table_id", crateEvent.getLootCrate().getConfig().getLootTableId());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
