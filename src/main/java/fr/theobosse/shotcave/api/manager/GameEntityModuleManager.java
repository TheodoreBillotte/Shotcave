package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.entities.IMobConfig;
import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;

public class GameEntityModuleManager {

    private static final HashMap<String, Class<? extends GameEntityModule>> modules = new HashMap<>();

    public static void addModule(String name, Class<? extends GameEntityModule> module) {
        modules.put(name, module);

        for (IMobConfig mobConfig : MobConfigManager.getMobConfigs()) {
            if (!mobConfig.getSection().contains(name))
                continue;
            ConfigurationSection section = mobConfig.getSection().getConfigurationSection(name);
            GameEntityModule moduleInstance = GameEntityModuleManager.getModule(name, section != null ? section : mobConfig.getSection());
            mobConfig.addModule(moduleInstance);

            if (moduleInstance instanceof GameEntityUpdateModule updateModule)
                mobConfig.addUpdateModule(updateModule);
        }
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
