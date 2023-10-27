package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.objects.entities.modules.custom.Phase;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class TimePhaseEntityModule extends GameEntityUpdateModule {

    private final String PHASE_PROPERTY = "time-phase";

    private final List<Phase> phases = new ArrayList<>();
    private int phaseDelay;

    public TimePhaseEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.phaseDelay = getSection().getInt("phase-delay", 20);

        phases.clear();
        for (String key : getSection().getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = getSection().getConfigurationSection(key);
            if (phaseSection == null) continue;

            Phase phase = new Phase();
            for (String moduleKey : phaseSection.getKeys(false)) {
                ConfigurationSection moduleSection = phaseSection.getConfigurationSection(moduleKey);
                if (moduleSection == null)
                    moduleSection = phaseSection;

                GameEntityModule module = GameEntityModuleManager.getModule(moduleKey, moduleSection);
                if (module == null)
                    continue;
                phase.addModule(module);
                module.onLoad();
            }
            phases.add(phase);
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setInt(PHASE_PROPERTY, 0);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        IDataContainer data = gameEntity.getDataContainer();
        int currentPhase = getPhase(data);

        if (gameEntity.getEntity().getTicksLived() % phaseDelay == 0) {
            currentPhase = (currentPhase + 1) % phases.size();
            data.setInt("phase", currentPhase);
        }

        for (GameEntityUpdateModule module : phases.get(currentPhase).getUpdateModules()) {
            module.onUpdate(gameEntity);
        }
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        for (GameEntityModule module : phases.get(getPhase(data)).getModules()) {
            module.onDamaged(event);
        }
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        for (GameEntityModule module : phases.get(getPhase(data)).getModules()) {
            module.onTargetChanged(event);
        }
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        for (GameEntityModule module : phases.get(getPhase(data)).getModules()) {
            module.onDeath(event);
        }
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        for (GameEntityModule module : phases.get(getPhase(data)).getModules()) {
            module.onDamagingGameLivingEntity(event);
        }
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        for (GameEntityModule module : phases.get(getPhase(data)).getModules()) {
            module.onDamagingGamePlayer(event);
        }
    }

    public int getPhase(IDataContainer data) {
        return data.getInt(PHASE_PROPERTY);
    }
}
