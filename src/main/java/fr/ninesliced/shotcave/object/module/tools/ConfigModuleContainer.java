package fr.ninesliced.shotcave.object.module.tools;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.manager.GameModuleManager;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigModuleContainer extends ModuleContainer {

    private final ConfigurationSection section;

    public ConfigModuleContainer() {
        this.section = null;
    }

    public ConfigModuleContainer(ConfigurationContext section, String path) {
        this(section.getConfigurationSection(), path);
    }

    public ConfigModuleContainer(ConfigurationSection section, String path) {
        if (section != null && section.isConfigurationSection(path))
            this.section = section.getConfigurationSection(path);
        else
            this.section = null;

        for (GameAction module : ConfigUtils.getGameActions(section, path)) {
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
