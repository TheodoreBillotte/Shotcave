package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerPickUpCollectibleEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

import java.util.List;

public class OnPickupPlayerModule extends GameAction {
     private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;

    public OnPickupPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.cancel = section.getBoolean("cancel", false);

        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), List.of("cancel"));
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerPickUpCollectibleEvent playerEvent))
            return;

        playerEvent.setCancelled(cancel.get(variablesPackage));

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_item", () -> playerEvent.getCollectible().getDroppedName(playerEvent.getAmount()));
        contextVariables.setString("event_amount", () -> String.valueOf(playerEvent.getAmount()));
        contextVariables.setString("event_cancel", () -> String.valueOf(playerEvent.isCancelled()));

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
