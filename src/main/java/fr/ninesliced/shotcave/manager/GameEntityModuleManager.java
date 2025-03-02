package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IGameEntityModuleManager;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameEntityModuleManager implements IGameEntityModuleManager {
    private static GameEntityModuleManager instance;

    public static GameEntityModuleManager getInstance() {
        if (instance == null)
            instance = new GameEntityModuleManager();
        return instance;
    }

    private final HashMap<String, Class<? extends GameEntityModule>> modules = new HashMap<>();

    public void load() {
        LoggerUtil.info("loading entity modules...");
        for (Map.Entry<String, Class<? extends GameEntityModule>> entry : modules.entrySet()) {
            String moduleName = entry.getKey();
            Class<? extends GameEntityModule> moduleClass = entry.getValue();
            for (IMobConfig mobConfig : MobConfigManager.getInstance().getMobConfigs()) {
                if (!mobConfig.getSection().contains(moduleName))
                    continue;

                if (mobConfig.hasModule(moduleClass)) {
                    mobConfig.loadModule(moduleClass);
                    continue;
                }

                ConfigurationSection section = mobConfig.getSection().getConfigurationSection(moduleName);
                GameEntityModule moduleInstance = getModule(moduleName, section != null ? section : mobConfig.getSection());
                if (moduleInstance == null)
                    continue;
                mobConfig.addModule(moduleInstance);
                moduleInstance.onLoad();

                if (moduleInstance instanceof GameEntityUpdateModule updateModule)
                    mobConfig.addUpdateModule(updateModule);
            }
        }
        LoggerUtil.info("loaded " + modules.size() + " entity modules");
    }

    public void addModule(String name, Class<? extends GameEntityModule> module) {
        modules.put(name, module);
    }

    public void removeModule(String name) {
        modules.remove(name);
    }

    public GameEntityModule getModule(String name, ConfigurationSection config) {
        Class<? extends GameEntityModule> module = modules.get(name);
        if (module == null)
            return null;

        try {
            return module.getConstructor(ConfigurationContext.class).newInstance(new ConfigurationContext(config));
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.fillInStackTrace();
            return null;
        }
    }

    public boolean hasModule(String name) {
        return modules.containsKey(name);
    }

    public List<String> getModuleNames() {
        return modules.keySet().stream().toList();
    }
}
