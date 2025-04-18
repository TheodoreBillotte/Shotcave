package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

import java.util.List;

public class OnDamagedEntityModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnDamagedEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("cancel", "damage");

        this.cancel = section.getBoolean("cancel", false);
        this.damage = section.getDouble("damage", -1);
        this.moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameLivingEntityDamagedEvent damagedEvent))
            return;

        damagedEvent.setCancelled(cancel.get(variablesPackage));

        double damage = this.damage.get(variablesPackage);
        if (damage > 0)
            damagedEvent.setDamage(damage);

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setString("event_damage", () -> String.valueOf(damagedEvent.getDamage()));
        contextVariables.setString("event_cancel", () -> String.valueOf(damagedEvent.isCancelled()));
        contextVariables.setString("event_reason", () -> damagedEvent.getReason().name());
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
    }
}
