package fr.theobosse.shotcave.object.entity.module.events;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.DoubleResult;

import java.util.List;

public class OnDamagedEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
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
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        event.setCancelled(cancel.get(variablesPackage));

        double damage = this.damage.get(variablesPackage);
        if (damage > 0)
            event.setDamage(damage);

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_damage", () -> String.valueOf(event.getDamage()));
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));
        contextVariables.setValue("event_reason", () -> event.getReason().name());
        IGameEntity damager = null;
        if (event.getLivingEntityDamager() != null)
            damager = event.getLivingEntityDamager();
        if (event.getGamePlayerDamager() != null)
            damager = event.getGamePlayerDamager();
        if (damager != null)
            damager.setEntityVariables(contextVariables, "damager");

        variablesPackage.addLocalVariable(contextVariables);
        moduleContainer.action(event, variablesPackage);
        variablesPackage.popLocalVariable();
    }
}
