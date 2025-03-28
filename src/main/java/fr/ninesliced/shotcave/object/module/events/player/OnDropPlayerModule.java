package fr.ninesliced.shotcave.object.module.events.player;

import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.types.BooleanResult;

import java.util.List;

public class OnDropPlayerModule extends GamePlayerModule {
     private ConfigModuleContainer moduleContainer;
     private BooleanResult cancel;

    public OnDropPlayerModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.cancel = section.getBoolean("cancel", false);

        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), List.of("cancel"));
    }

    @Override
    public void onDrop(fr.ninesliced.shotcave.api.event.player.GamePlayerDropEvent event, fr.ninesliced.shotcave.variables.VariablesPackage variablesPackage) {
        event.setCancelled(cancel.get(variablesPackage));

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_item", () -> event.getDropItem().getName());
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
