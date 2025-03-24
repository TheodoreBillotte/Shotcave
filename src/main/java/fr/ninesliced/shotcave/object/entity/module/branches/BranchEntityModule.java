package fr.ninesliced.shotcave.object.entity.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.object.entity.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class BranchEntityModule extends GameEntityUpdateModule {

    List<ConfigModuleContainer> branches = new ArrayList<>();

    public BranchEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        section.getKeys(false).forEach(key -> branches.add(new ConfigModuleContainer(section.getConfigurationSection(key))));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onSpawn(event, variablesPackage))
        );
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onDamaged(event, variablesPackage))
        );
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onDeath(event, variablesPackage))
        );
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onDamagingGamePlayer(event, variablesPackage))
        );
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onDamagingGameLivingEntity(event, variablesPackage))
        );
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityModule.class)
                        .forEach(m -> m.onTargetChanged(event, variablesPackage))
        );
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch ->
                branch.getModules(GameEntityUpdateModule.class)
                        .forEach(m -> m.onUpdate(event, variablesPackage))
        );
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.action(event, variablesPackage));
    }
}
