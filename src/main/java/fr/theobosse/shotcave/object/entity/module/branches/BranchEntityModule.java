package fr.theobosse.shotcave.object.entity.module.branches;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class BranchEntityModule extends GameEntityUpdateModule {

    List<ModuleContainer> branches = new ArrayList<>();

    public BranchEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        section.getKeys(false).forEach(key -> branches.add(new ModuleContainer(section.getConfigurationSection(key))));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onSpawn(event, variablesPackage)));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamaged(event, variablesPackage)));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDeath(event, variablesPackage)));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamagingGamePlayer(event, variablesPackage)));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage)));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onTargetChanged(event, variablesPackage)));
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getUpdateModules().forEach(module -> module.onUpdate(event, variablesPackage)));
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.action(event, variablesPackage)));
    }
}
