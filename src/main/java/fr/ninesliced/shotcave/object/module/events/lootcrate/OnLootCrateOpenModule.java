package fr.ninesliced.shotcave.object.module.events.lootcrate;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateOpenEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class OnLootCrateOpenModule extends GameAction {
    private ConfigModuleContainer moduleContainer;

    public OnLootCrateOpenModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-open") ? "" : "on-open";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameLootCrateOpenEvent openEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        openEvent.getOpener().setVariables(contextVariables, "opener");
        contextVariables.setDouble("event_damage", openEvent::getDamage, openEvent::setDamage);
        contextVariables.setString("event_cause", () -> openEvent.getCause().toString(), null);
        contextVariables.setBoolean("event_cancelled", openEvent::isCancelled, openEvent::setCancelled);
        contextVariables.setBoolean("event_should_loot", openEvent::shouldLoot, openEvent::setLoot);

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();
    }
}
