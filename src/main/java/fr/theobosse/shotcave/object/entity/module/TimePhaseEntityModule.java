package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class TimePhaseEntityModule extends GameEntityUpdateModule {

    private final String PHASE_PROPERTY = "time-phase";

    private final List<ModuleContainer> moduleContainers = new ArrayList<>();
    private int phaseDelayTicks;

    public TimePhaseEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.phaseDelayTicks = getSection().getInt("phase-delay", 20);

        moduleContainers.clear();
        for (String key : getSection().getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = getSection().getConfigurationSection(key);
            if (phaseSection == null)
                continue;

            moduleContainers.add(new ModuleContainer(phaseSection));
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        event.getGameEntity().getEntity().setTicksLived(1);
        setPhase(data, 0);

        moduleContainers.get(0).getModules().forEach(module -> module.onSpawn(event));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity) {
        IDataContainer data = gameEntity.getDataContainer();
        int currentPhase = getPhase(data);

        if (gameEntity.getEntity().getTicksLived() % phaseDelayTicks == 0) {
            currentPhase = (currentPhase + 1) % moduleContainers.size();
            setPhase(data, currentPhase);
            moduleContainers.get(currentPhase).getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity)));
        }

        moduleContainers.get(currentPhase).getUpdateModules().forEach(module -> module.onUpdate(gameEntity));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamaged(event));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onTargetChanged(event));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDeath(event));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamagingGameLivingEntity(event));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getModules().forEach(module -> module.onDamagingGamePlayer(event));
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
