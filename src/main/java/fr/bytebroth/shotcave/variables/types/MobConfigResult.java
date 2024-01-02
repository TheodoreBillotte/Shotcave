package fr.bytebroth.shotcave.variables.types;

import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import fr.bytebroth.shotcave.manager.MobConfigManager;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class MobConfigResult {

    private final StringResult rawValue;

    public MobConfigResult(ConfigurationSection section, String key, String defaultEntityId) {
        this.rawValue = new StringResult(section, key, defaultEntityId);
    }

    public IMobConfig get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result != null)
            return MobConfigManager.getMobConfigStatic(result);
        return null;
    }

}
