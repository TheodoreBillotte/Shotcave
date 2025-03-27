package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IGameModuleManager;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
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

    private void loadModule(String name, Class<? extends GameAction> moduleClass) {
        loadEntityModules(name, moduleClass);
        loadArmorModules(name, moduleClass);
    }

    private void loadEntityModules(String name, Class<? extends GameAction> moduleClass) {
        for (IMobConfig mobConfig : MobConfigManager.getInstance().getMobConfigs()) {
            if (!mobConfig.getSection().contains(name))
                continue;

            if (mobConfig.hasModule(moduleClass)) {
                mobConfig.loadModule(moduleClass);
                continue;
            }

            ConfigurationSection section = mobConfig.getSection().getConfigurationSection(name);
            GameAction moduleInstance = getModule(name, section != null ? section : mobConfig.getSection());

            if (moduleInstance == null)
                continue;

            mobConfig.addModule(moduleInstance);
            moduleInstance.onLoad();
        }
    }

    private void loadArmorModules(String name, Class<? extends GameAction> moduleClass) {
        for (Armor armor : ArmorManager.getInstance().getArmors()) {
            if (!armor.getSection().contains(name))
                continue;

            if (armor.hasModule(moduleClass)) {
                armor.loadModule(moduleClass);
                continue;
            }

            ConfigurationSection section = armor.getSection().getConfigurationSection(name);
            GameAction moduleInstance = getModule(name, section != null ? section : armor.getSection());

            if (moduleInstance == null)
                continue;

            armor.addModule(moduleInstance);
            moduleInstance.onLoad();
        }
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
