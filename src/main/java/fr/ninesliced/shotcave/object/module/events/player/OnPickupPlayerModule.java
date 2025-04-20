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
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnPickupPlayerModule extends GameAction {
     private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;

    public OnPickupPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-pickup") ? "" : "on-pickup";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerPickUpCollectibleEvent playerEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_item", playerEvent.getCollectible().getCollectibleId());
        contextVariables.setInt("event_amount", playerEvent.getAmount());
        contextVariables.setBoolean("event_cancel", playerEvent.isCancelled());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();

        playerEvent.setCancelled(contextVariables.getValue("event_cancel").getBoolean());
    }
}
