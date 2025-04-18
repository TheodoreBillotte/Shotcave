package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerBuyEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

import java.util.List;

public class OnBuyPlayerModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;

    public OnBuyPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        List<String> blacklist = List.of("cancel");

        this.cancel = section.getBoolean("cancel", false);

        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerBuyEvent buyEvent))
            return;

        buyEvent.setCancelled(cancel.get(variablesPackage));

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_item", () -> buyEvent.getBuyingItem().getName());
        contextVariables.setString("event_price", () -> String.valueOf(buyEvent.getPrice()));
        contextVariables.setString("event_cancel", () -> String.valueOf(buyEvent.isCancelled()));

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
