package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameEntityModuleManager {

    private static final HashMap<String, Class<? extends GameEntityModule>> modules = new HashMap<>();

    public static void load() {
        for (Map.Entry<String, Class<? extends GameEntityModule>> entry : modules.entrySet()) {
            String moduleName = entry.getKey();
            Class<? extends GameEntityModule> moduleClass = entry.getValue();
            for (IMobConfig mobConfig : MobConfigManager.getMobConfigs()) {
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
    }

    public static void addModule(String name, Class<? extends GameEntityModule> module) {
        modules.put(name, module);
    }

    public static void removeModule(String name) {
        modules.remove(name);
    }

    public static GameEntityModule getModule(String name, ConfigurationSection config) {
        Class<? extends GameEntityModule> module = modules.get(name);
        if (module == null)
            return null;

        try {
            return module.getConstructor(ConfigurationSection.class).newInstance(config);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.fillInStackTrace();
            return null;
        }
    }

    public static boolean hasModule(String name) {
        return modules.containsKey(name);
    }

    public static List<String> getModuleNames() {
        return modules.keySet().stream().toList();
    }

}
