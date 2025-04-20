package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGamePlayerEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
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

public class OnDamagePlayerEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnDamagePlayerEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("on-damage-player") ? "" : "on-damage-player";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameLivingEntityDamageGamePlayerEvent damageEvent))
            return;

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_damage", () -> String.valueOf(damageEvent.getDamage()));
        contextVariables.setString("event_cancel", () -> String.valueOf(damageEvent.isCancelled()));
        if (damageEvent.getVictim() != null)
            damageEvent.getVictim().setVariables(contextVariables, "victim");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage, object);
        variablesPackage.popLocalVariable();

        boolean canceled = contextVariables.getValue("event_cancel").getBoolean();
        double damage = contextVariables.getValue("event_damage").getDouble();

        damageEvent.setDamage(Math.max(0, damage));
        damageEvent.setCancelled(canceled);
    }
}
