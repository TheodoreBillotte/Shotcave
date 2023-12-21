package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class BranchEntityModule extends GameEntityUpdateModule {

    List<ModuleContainer> branches = new ArrayList<>();

    public BranchEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();

        section.getKeys(false).forEach(key -> branches.add(new ModuleContainer(section.getConfigurationSection(key))));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onSpawn(event)));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamaged(event)));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDeath(event)));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamagingGamePlayer(event)));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onDamagingGameLivingEntity(event)));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        branches.forEach(branch -> branch.getModules().forEach(module -> module.onTargetChanged(event)));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        branches.forEach(branch -> branch.getUpdateModules().forEach(module -> module.onUpdate(gameEntity)));
    }
}
