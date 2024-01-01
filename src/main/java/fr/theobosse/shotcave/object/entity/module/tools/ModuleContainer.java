package fr.theobosse.shotcave.object.entity.module.tools;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class ModuleContainer {

    private final List<GameEntityModule> modules = new ArrayList<>();
    private final List<GameEntityUpdateModule> updateModules = new ArrayList<>();

    public ModuleContainer() {
    }

    public ModuleContainer(ConfigurationSection section) {
        this(section, new ArrayList<>());
    }

    public ModuleContainer(ConfigurationSection section, String... blacklist) {
        this(section, List.of(blacklist));
    }

    public ModuleContainer(ConfigurationContext section, List<String> blacklist) {
        this(section.getConfigurationSection(), blacklist);
    }

    public ModuleContainer(ConfigurationContext section, String... blacklist) {
        this(section.getConfigurationSection(), List.of(blacklist));
    }

    public ModuleContainer(ConfigurationSection section, List<String> blacklist) {
        if (section == null)
            return;
        for (String key : section.getKeys(false)) {
            if (blacklist.contains(key))
                continue;

            ConfigurationSection moduleSection = section.getConfigurationSection(key);
            if (moduleSection == null)
                moduleSection = section;

            GameEntityModule module = GameEntityModuleManager.getModuleStatic(key, moduleSection);
            if (module == null)
                continue;
            addModule(module);
            module.onLoad();
        }
    }

    public void addModule(GameEntityModule module) {
        modules.add(module);

        if (module instanceof GameEntityUpdateModule updateModule) {
            updateModules.add(updateModule);
        }
    }

    public void removeModule(GameEntityModule module) {
        modules.remove(module);

        if (module instanceof GameEntityUpdateModule updateModule) {
            updateModules.remove(updateModule);
        }
    }

    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.action(event, variablesPackage));
    }

    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onSpawn(event, variablesPackage));
    }

    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onDeath(event, variablesPackage));
    }

    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onDamagingGameLivingEntity(event, variablesPackage));
    }

    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onDamagingGamePlayer(event, variablesPackage));
    }

    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onDamaged(event, variablesPackage));
    }

    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.onTargetChanged(event, variablesPackage));
    }

    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        updateModules.forEach(module -> module.onUpdate(event, variablesPackage));
    }
}
