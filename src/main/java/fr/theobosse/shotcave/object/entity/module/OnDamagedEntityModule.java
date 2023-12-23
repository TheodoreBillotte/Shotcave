package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnDamagedEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private boolean cancel;
    private int damage;

    public OnDamagedEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        List<String> blacklist = List.of("cancel", "damage");

        this.cancel = section.getBoolean("cancel", false);
        this.damage = section.getInt("damage", -1);
        this.moduleContainer = new ModuleContainer(section, blacklist);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        event.setCancelled(cancel);
        if (damage > 0)
            event.setDamage(damage);

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_damage", () -> String.valueOf(event.getDamage()));
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));
        contextVariables.setValue("event_reason", () -> event.getReason().name());

        variablesPackage.addLocalVariable(contextVariables);
        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity()), variablesPackage));
        variablesPackage.popLocalVariable();
    }
}
