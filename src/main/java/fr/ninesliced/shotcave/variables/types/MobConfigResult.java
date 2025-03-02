package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class MobConfigResult {

    private final StringResult rawValue;

    public MobConfigResult(ConfigurationSection section, String key, String defaultEntityId) {
        this.rawValue = new StringResult(section, key, defaultEntityId);
    }

    public IMobConfig get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result != null)
            return MobConfigManager.getInstance().getMobConfig(result);
        return null;
    }

}
