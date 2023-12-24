package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnRetargetEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private BooleanResult cancel;

    public OnRetargetEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        List<String> blacklist = List.of("cancel");

        this.cancel = section.getBoolean("cancel", false);
        this.moduleContainer = new ModuleContainer(section.getConfigurationSection(), blacklist);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        event.setCancelled(cancel.get(variablesPackage));

        ContextVariables contextVariables = new ContextVariables();
        contextVariables.setValue("event_cancel", () -> String.valueOf(event.isCancelled()));
        contextVariables.setValue("event_target_uuid", () -> event.getTarget().getUniqueId().toString());
        contextVariables.setValue("event_target_name", () -> event.getTarget().getName());

        variablesPackage.addLocalVariable(contextVariables);
        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity()), variablesPackage));
        variablesPackage.popLocalVariable();
    }
}
