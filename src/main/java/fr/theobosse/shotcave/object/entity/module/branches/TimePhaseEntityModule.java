package fr.theobosse.shotcave.object.entity.module.branches;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import net.minecraft.util.Tuple;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class TimePhaseEntityModule extends GameEntityUpdateModule {

    private final String PHASE_PROPERTY = "time-phase";

    private final List<Tuple<ModuleContainer, Integer>> moduleContainers = new ArrayList<>();

    public TimePhaseEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        int defaultDelay = section.getInt("phase-delay", 20);

        moduleContainers.clear();
        for (String key : section.getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = section.getConfigurationSection(key);
            if (phaseSection == null)
                continue;

            int delay;
            if (phaseSection.contains("delay") && phaseSection.isInt("delay"))
                delay = phaseSection.getInt("delay");
            else
                delay = defaultDelay;

            moduleContainers.add(new Tuple<>(new ModuleContainer(phaseSection, List.of("delay")), delay));
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        event.getGameEntity().getEntity().setTicksLived(1);
        setPhase(data, 0);

        moduleContainers.get(0).getA().getModules().forEach(module -> module.onSpawn(event, variablesPackage));
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        IDataContainer data = gameEntity.getDataContainer();
        int currentPhase = getPhase(data);
        Tuple<ModuleContainer, Integer> phase = this.moduleContainers.get(currentPhase);

        if (gameEntity.getEntity().getTicksLived() % phase.getB() == 0) {
            currentPhase = (currentPhase + 1) % moduleContainers.size();
            setPhase(data, currentPhase);
            moduleContainers.get(currentPhase).getA().getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity), variablesPackage));
        }

        moduleContainers.get(currentPhase).getA().getUpdateModules().forEach(module -> module.onUpdate(event, variablesPackage));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getA().getModules().forEach(module -> module.onDamaged(event, variablesPackage));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getA().getModules().forEach(module -> module.onTargetChanged(event, variablesPackage));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getA().getModules().forEach(module -> module.onDeath(event, variablesPackage));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getA().getModules().forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        moduleContainers.get(getPhase(data)).getA().getModules().forEach(module -> module.onDamagingGamePlayer(event, variablesPackage));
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
