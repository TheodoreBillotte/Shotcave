package fr.ninesliced.shotcave.object.entity.module.tools;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.entity.module.GameAction;
import fr.ninesliced.shotcave.api.object.entity.module.ModuleContainer;
import fr.ninesliced.shotcave.api.object.entity.module.UpdateModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.manager.GameModuleManager;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class ConfigModuleContainer extends ModuleContainer {

    public ConfigModuleContainer() {
    }

    public ConfigModuleContainer(ConfigurationSection section) {
        this(section, new ArrayList<>());
    }

    public ConfigModuleContainer(ConfigurationSection section, String... blacklist) {
        this(section, List.of(blacklist));
    }

    public ConfigModuleContainer(ConfigurationContext section, List<String> blacklist) {
        this(section.getConfigurationSection(), blacklist);
    }

    public ConfigModuleContainer(ConfigurationContext section, String... blacklist) {
        this(section.getConfigurationSection(), List.of(blacklist));
    }

    public ConfigModuleContainer(ConfigurationSection section, List<String> blacklist) {
        if (section == null)
            return;
        for (String key : section.getKeys(false)) {
            if (blacklist.contains(key))
                continue;

            ConfigurationSection moduleSection = section.getConfigurationSection(key);
            if (moduleSection == null)
                moduleSection = section;

            GameAction module = GameModuleManager.getInstance().getModule(key, moduleSection);
            if (module == null)
                continue;
            addModule(module);
            module.onLoad();
        }
    }

    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        modules.forEach(module -> module.action(event, variablesPackage));
    }
}
