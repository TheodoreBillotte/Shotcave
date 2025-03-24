package fr.ninesliced.shotcave.object.entity.module.events;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGameLivingEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

import java.util.List;

public class OnDamageEntityModule extends GameEntityModule {
    private ConfigModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnDamageEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("cancel", "damage");

        this.cancel = section.getBoolean("cancel", false);
        this.damage = section.getDouble("damage", -1);
        moduleContainer = new ConfigModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        event.setCancelled(cancel.get(variablesPackage));
        double damage = this.damage.get(variablesPackage);
        if (damage > 0)
            event.setDamage(damage);

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_damage", () -> String.valueOf(event.getDamage()));
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));
        if (event.getVictim() != null)
            event.getVictim().setEntityVariables(contextVariables, "victim");

        variablesPackage.pushLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
