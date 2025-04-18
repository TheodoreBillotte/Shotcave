package fr.ninesliced.shotcave.object.module.tools;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.manager.GameModuleManager;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class ConfigModuleContainer extends ModuleContainer {

    private final ConfigurationSection section;

    public ConfigModuleContainer() {
        this.section = null;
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
        this.section = section;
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

    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        modules.forEach(module -> module.action(event, variablesPackage, object));
    }

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
