package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnDamagedEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;

    public OnDamagedEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-damaged") ? "" : "on-damaged";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (event instanceof GameLivingEntityDamagedEvent damagedEvent) {
            ContextVariables contextVariables = new ContextVariables();
            contextVariables.setDouble("event_damage", damagedEvent::getDamage, damagedEvent::setDamage);
            contextVariables.setBoolean("event_cancel", damagedEvent::isCancelled, damagedEvent::setCancelled);
            contextVariables.setString("event_reason", () -> damagedEvent.getReason().name(), null);

            IGameEntity damager = null;
            if (damagedEvent.getLivingEntityDamager() != null)
                damager = damagedEvent.getLivingEntityDamager();
            if (damagedEvent.getGamePlayerDamager() != null)
                damager = damagedEvent.getGamePlayerDamager();
            if (damager != null)
                damager.setVariables(contextVariables, "damager");

            variablesPackage.pushLocalVariable(contextVariables);
            moduleContainer.action(event, variablesPackage, object);
            variablesPackage.popLocalVariable();
        } else if (event instanceof GameLootCrateDamagedEvent damagedEvent) {
            ContextVariables contextVariables = new ContextVariables();
            damagedEvent.getOpener().setVariables(contextVariables, "opener");
            damagedEvent.getWeapon().setVariables(contextVariables, "weapon");
            contextVariables.setDouble("event_damage", damagedEvent::getDamage, damagedEvent::setDamage);
            contextVariables.setString("event_cause", () -> damagedEvent.getCause().toString(), null);
            contextVariables.setBoolean("event_cancel", damagedEvent::isCancelled, damagedEvent::setCancelled);

            variablesPackage.pushLocalVariable(contextVariables);
            moduleContainer.action(event, variablesPackage, object);
            variablesPackage.popLocalVariable();
        }
    }
}
