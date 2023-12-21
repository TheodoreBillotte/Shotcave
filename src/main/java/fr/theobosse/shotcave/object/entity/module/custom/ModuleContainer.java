package fr.theobosse.shotcave.object.entity.module.custom;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.GameEntityModuleManager;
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

    public ModuleContainer(ConfigurationSection section, List<String> blacklist) {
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

    public List<GameEntityModule> getModules() {
        return modules;
    }

    public List<GameEntityUpdateModule> getUpdateModules() {
        return updateModules;
    }
}
