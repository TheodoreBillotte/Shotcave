package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IGameModuleManager;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.entity.module.GameAction;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityAction;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameModuleManager implements IGameModuleManager {
    private static GameModuleManager instance;

    public static GameModuleManager getInstance() {
        if (instance == null)
            instance = new GameModuleManager();
        return instance;
    }

    private final HashMap<String, Class<? extends GameAction>> modules = new HashMap<>();

    public void load() {
        LoggerUtil.info("loading modules...");
        for (Map.Entry<String, Class<? extends GameAction>> entry : modules.entrySet()) {
            String moduleName = entry.getKey();
            Class<? extends GameAction> moduleClass = entry.getValue();
            loadModule(moduleName, moduleClass);
        }
        LoggerUtil.info("loaded " + modules.size() + " modules");
    }

    private List<GameAction> loadModule(String name, Class<? extends GameAction> moduleClass) {
        List<GameAction> modules = new ArrayList<>();

        modules.add(loadEntityModule(name, moduleClass));
        modules.forEach(GameAction::onLoad);

        return modules;
    }

    private GameEntityAction loadEntityModule(String name, Class<? extends GameAction> moduleClass) {
        GameEntityModule moduleInstance = null;

        for (IMobConfig mobConfig : MobConfigManager.getInstance().getMobConfigs()) {
            if (!mobConfig.getSection().contains(name))
                continue;

            if (mobConfig.hasModule(moduleClass)) {
                mobConfig.loadModule(moduleClass);
                continue;
            }

            ConfigurationSection section = mobConfig.getSection().getConfigurationSection(name);
            moduleInstance = getModule(name, section != null ? section :
                    mobConfig.getSection()) instanceof GameEntityModule entityModule ? entityModule : null;

            if (moduleInstance == null)
                continue;

            mobConfig.addModule(moduleInstance);
            moduleInstance.onLoad();
        }

        return moduleInstance;
    }

    public void addModule(String name, Class<? extends GameAction> module) {
        modules.put(name, module);
    }

    public void removeModule(String name) {
        modules.remove(name);
    }

    public GameAction getModule(String name, ConfigurationSection config) {
        Class<? extends GameAction> module = modules.get(name);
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
