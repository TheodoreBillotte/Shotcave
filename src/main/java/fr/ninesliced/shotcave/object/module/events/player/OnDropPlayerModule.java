package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerDropEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnDropPlayerModule extends GameAction {
     private ConfigModuleContainer moduleContainer;

    public OnDropPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-drop") ? "" : "on-drop";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GamePlayerDropEvent dropEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_item", dropEvent.getDropItem().getName());
        contextVariables.setBoolean("event_cancel", dropEvent.isCancelled());

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();

        boolean canceled = contextVariables.getValue("event_cancel").getBoolean();

        dropEvent.setCancelled(canceled);
    }
}
