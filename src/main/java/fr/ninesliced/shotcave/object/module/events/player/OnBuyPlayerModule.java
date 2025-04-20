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
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnBuyPlayerModule extends GameAction {
    private ConfigModuleContainer moduleContainer;

    public OnBuyPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-buy") ? "" : "on-buy";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerBuyEvent buyEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_item", () -> buyEvent.getBuyingItem().getName());
        contextVariables.setString("event_price", () -> String.valueOf(buyEvent.getPrice()));
        contextVariables.setString("event_cancel", () -> String.valueOf(buyEvent.isCancelled()));

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();

        boolean canceled = contextVariables.getValue("event_cancel").getBoolean();

        buyEvent.setCancelled(canceled);
    }
}
