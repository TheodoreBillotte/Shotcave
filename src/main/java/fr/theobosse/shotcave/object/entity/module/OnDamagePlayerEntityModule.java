package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGamePlayerEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.DoubleResult;
import fr.theobosse.shotcave.variables.types.IntResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnDamagePlayerEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private BooleanResult cancel;
    private DoubleResult damage;

    public OnDamagePlayerEntityModule(ConfigurationContext section) {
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
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        event.setCancelled(cancel.get(variablesPackage));
        double damage = this.damage.get(variablesPackage);
        if (damage > 0)
            event.setDamage(damage);

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_damage", () -> String.valueOf(event.getDamage()));
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));
        contextVariables.setValue("event_victim_uuid", () -> event.getVictim().getEntity().getUniqueId().toString());
        contextVariables.setValue("event_victim_id", () -> event.getVictim().getId());
        contextVariables.setValue("event_victim_name", () -> event.getVictim().getPlayer().getName());

        variablesPackage.addLocalVariable(contextVariables);
        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity()), variablesPackage));
        variablesPackage.popLocalVariable();
    }
}
