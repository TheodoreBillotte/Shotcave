package fr.theobosse.shotcave.object.entity.module.branches;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.tools.ModuleContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import net.minecraft.util.Tuple;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HealthPhaseEntityModule extends GameEntityUpdateModule {
    private final String PHASE_PROPERTY = "health-phase";

    private final List<ModuleContainer> moduleContainers = new ArrayList<>();
    private int[] healthCaps;

    public HealthPhaseEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        List<Tuple<Integer, ModuleContainer>> healthCapsList = new ArrayList<>();

        moduleContainers.clear();
        for (String key : section.getKeys(false)) {
            ConfigurationSection phaseSection = section.getConfigurationSection(key);
            if (phaseSection == null) continue;

            int healthCap;
            try {
                healthCap = Integer.parseInt(key);
                if (healthCap < 0 || healthCap > 100) {
                    LoggerUtil.warning("Invalid health percentage cap (must be between 0 and 100): " + key);
                    continue;
                }
            } catch (NumberFormatException e) {
                LoggerUtil.warning("Invalid health percentage cap (must be an integer): " + key);
                continue;
            }

            ModuleContainer moduleContainer = new ModuleContainer(phaseSection);
            healthCapsList.add(new Tuple<>(healthCap, moduleContainer));
        }

        if (healthCapsList.stream().noneMatch(e -> e.getA() == 100)) {
            LoggerUtil.warning("No phase with 100% health cap found, adding one");
            healthCapsList.add(new Tuple<>(0, new ModuleContainer()));
        }

        healthCapsList = healthCapsList.stream().sorted(Comparator.comparingInt(e -> -e.getA())).toList();
        healthCaps = new int[healthCapsList.size()];
        for (int i = 0; i < healthCapsList.size(); i++) {
            healthCaps[i] = healthCapsList.get(i).getA();
            moduleContainers.add(healthCapsList.get(i).getB());
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        event.getGameEntity().getDataContainer().setInt(PHASE_PROPERTY, -1);

        moduleContainers.get(0).getModules().forEach(module -> module.onSpawn(event, variablesPackage));
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        double healthPercentage = (gameEntity.getHealth() / gameEntity.getMaxHealth()) * 100;
        if (currentPhase < moduleContainers.size() - 1) {
            int healthCap = healthCaps[currentPhase + 1];

            if (healthPercentage <= healthCap) {
                currentPhase = increasePhase(gameEntity);
                moduleContainers.get(currentPhase).getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity), variablesPackage));
            }
        }

        moduleContainers.get(currentPhase).getModules().forEach(module -> module.onDamaged(event, variablesPackage));
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        moduleContainers.get(currentPhase).getModules().forEach(module -> module.onDeath(event, variablesPackage));
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        moduleContainers.get(currentPhase).getModules().forEach(module -> module.onDamagingGamePlayer(event, variablesPackage));
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        moduleContainers.get(currentPhase).getModules().forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage));
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        moduleContainers.get(currentPhase).getModules().forEach(module -> module.onTargetChanged(event, variablesPackage));
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        int currentPhase = getPhase(gameEntity);

        moduleContainers.get(currentPhase).getUpdateModules().forEach(module -> module.onUpdate(event, variablesPackage));
    }

    public int getPhase(IGameConfigurableEntity gameEntity) {
        int phase = gameEntity.getDataContainer().getInt(PHASE_PROPERTY);
        if (phase < 0 && gameEntity instanceof IGameLivingEntity livingEntity)
            phase = calculatePhase(livingEntity);
        return phase;
    }

    public int increasePhase(IGameConfigurableEntity gameEntity) {
        int currentPhase = getPhase(gameEntity);
        currentPhase = (currentPhase + 1) % moduleContainers.size();
        gameEntity.getDataContainer().setInt(PHASE_PROPERTY, currentPhase);
        return currentPhase;
    }

    public int calculatePhase(IGameLivingEntity entity) {
        double healthPercentage = (entity.getHealth() / entity.getMaxHealth()) * 100;
        for (int i = 0; i < healthCaps.length; i++) {
            if (healthPercentage <= healthCaps[i]) {
                return i;
            }
        }
        return healthCaps.length - 1;
    }
}
