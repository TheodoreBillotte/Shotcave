package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.objects.entities.modules.custom.Phase;
import fr.theobosse.shotcave.tools.LoggerUtil;
import net.minecraft.util.Tuple;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HealthPhaseEntityModule extends GameEntityUpdateModule {
    private final String PHASE_PROPERTY = "health-phase";

    private final List<Phase> phases = new ArrayList<>();
    private int[] healthCaps;

    public HealthPhaseEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        List<Tuple<Integer, Phase>> healthCapsList = new ArrayList<>();

        phases.clear();
        for (String key : getSection().getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = getSection().getConfigurationSection(key);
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

            Phase phase = new Phase();
            healthCapsList.add(new Tuple<>(healthCap, phase));
            for (String moduleKey : phaseSection.getKeys(false)) {
                ConfigurationSection moduleSection = phaseSection.getConfigurationSection(moduleKey);
                if (moduleSection == null)
                    moduleSection = phaseSection;

                GameEntityModule module = GameEntityModuleManager.getModuleStatic(moduleKey, moduleSection);
                if (module == null)
                    continue;
                phase.addModule(module);
                module.onLoad();
            }
        }

        if (healthCapsList.stream().noneMatch(e -> e.getA() == 100)) {
            LoggerUtil.warning("No phase with 100% health cap found, adding one");
            healthCapsList.add(new Tuple<>(0, new Phase()));
        }

        healthCapsList = healthCapsList.stream().sorted(Comparator.comparingInt(e -> -e.getA())).toList();
        healthCaps = new int[healthCapsList.size()];
        for (int i = 0; i < healthCapsList.size(); i++) {
            healthCaps[i] = healthCapsList.get(i).getA();
            phases.add(healthCapsList.get(i).getB());
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        event.getGameEntity().getDataContainer().setInt(PHASE_PROPERTY, -1);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        double healthPercentage = (gameEntity.getHealth() / gameEntity.getMaxHealth()) * 100;
        if (currentPhase < phases.size() - 1) {
            int healthCap = healthCaps[currentPhase + 1];

            if (healthPercentage <= healthCap) {
                currentPhase = increasePhase(gameEntity);
                LoggerUtil.info("Entity " + gameEntity.getEntity().getUniqueId() + " is now in phase " + currentPhase);
            }
        }

        for (GameEntityModule module : phases.get(currentPhase).getModules()) {
            module.onDamaged(event);
        }
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        for (GameEntityModule module : phases.get(currentPhase).getModules()) {
            module.onDeath(event);
        }
    }

    @Override
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        for (GameEntityModule module : phases.get(currentPhase).getModules()) {
            module.onDamagingGamePlayer(event);
        }
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        for (GameEntityModule module : phases.get(currentPhase).getModules()) {
            module.onDamagingGameLivingEntity(event);
        }
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        IGameLivingEntity gameEntity = event.getGameLivingEntity();
        int currentPhase = getPhase(gameEntity);

        for (GameEntityModule module : phases.get(currentPhase).getModules()) {
            module.onTargetChanged(event);
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        int currentPhase = getPhase(gameEntity);

        for (GameEntityUpdateModule module : phases.get(currentPhase).getUpdateModules()) {
            module.onUpdate(gameEntity);
        }
    }

    public int getPhase(IGameEntity gameEntity) {
        int phase = gameEntity.getDataContainer().getInt(PHASE_PROPERTY);
        if (phase < 0 && gameEntity instanceof IGameLivingEntity livingEntity)
            phase = calculatePhase(livingEntity);
        return phase;
    }

    public int increasePhase(IGameEntity gameEntity) {
        int currentPhase = getPhase(gameEntity);
        currentPhase = (currentPhase + 1) % phases.size();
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
