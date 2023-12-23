package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.IntResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class TimePhaseEntityModule extends GameEntityUpdateModule {

    private final String PHASE_PROPERTY = "time-phase";

    private final List<ModuleContainer> moduleContainers = new ArrayList<>();
    private IntResult phaseDelay;

    public TimePhaseEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        this.phaseDelay = getSection().getInt("phase-delay", 20);

        moduleContainers.clear();
        for (String key : section.getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = section.getConfigurationSection(key);
            if (phaseSection == null)
                continue;

            moduleContainers.add(new ModuleContainer(phaseSection));
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        event.getGameEntity().getEntity().setTicksLived(1);
        setPhase(data, 0);

        moduleContainers.get(0).getModules().forEach(module -> module.onSpawn(event, variablesPackage));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity, VariablesPackage variablesPackage) {
        IDataContainer data = gameEntity.getDataContainer();
        int currentPhase = getPhase(data);

        if (gameEntity.getEntity().getTicksLived() % phaseDelay.get(variablesPackage) == 0) {
            currentPhase = (currentPhase + 1) % moduleContainers.size();
            setPhase(data, currentPhase);
            moduleContainers.get(currentPhase).getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity), variablesPackage));
        }

        moduleContainers.get(currentPhase).getUpdateModules().forEach(module -> module.onUpdate(gameEntity, variablesPackage));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamaged(event, variablesPackage));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onTargetChanged(event, variablesPackage));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDeath(event, variablesPackage));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamagingGamePlayer(event, variablesPackage));
    }

    public int getPhase(IDataContainer data) {
        if (!data.containsInt(PHASE_PROPERTY)) {
            data.setInt(PHASE_PROPERTY, 0);
        }
        return data.getInt(PHASE_PROPERTY);
    }

    public void setPhase(IDataContainer data, int phase) {
        data.setInt(PHASE_PROPERTY, phase);
    }
}
