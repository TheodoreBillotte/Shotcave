package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IGameModuleManager;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import org.bukkit.configuration.ConfigurationSection;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;

public class ModuleManager implements IGameModuleManager {
    private static ModuleManager instance;

    public static ModuleManager getInstance() {
        if (instance == null)
            instance = new ModuleManager();
        return instance;
    }

    private final HashMap<String, Class<? extends GameAction>> modules = new HashMap<>();

    public void load() {
        LoggerUtil.info("loading modules...");
        loadModules(MobConfigManager.getInstance().getMobConfigs());
        loadModules(ArmorManager.getInstance().getArmors());
        loadModules(ArmorManager.getInstance().getArmorSets());
        loadModules(ArmorManager.getInstance().getArmorSetSteps());
        loadModules(WeaponManager.getInstance().getWeapons());
        loadModules(BulletManager.getInstance().getBulletConfigs());
        loadModules(LootCrateManager.getInstance().getLootCrateConfigs());
        loadModules(ChemistryManager.getInstance().getEffects());
        loadModules(ChemistryManager.getInstance().getReactions());
        LoggerUtil.info("loaded " + modules.size() + " modules");
    }

    private void loadModules() {
    }

    private <T extends IModuleContainer> void loadModules(List<T> containers) {
        for (IModuleContainer container : containers) {
            List<GameAction> modules = ConfigUtils.getGameActions(container.getSection(), "modules");

            try {
                modules.forEach(module -> {
                    container.addModule(module);
                    module.onLoad();
                });
            } catch (Exception e) {
                LoggerUtil.warning("Error while loading modules for " + container.getSection().getName() + ": " + e.getMessage());
            }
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
