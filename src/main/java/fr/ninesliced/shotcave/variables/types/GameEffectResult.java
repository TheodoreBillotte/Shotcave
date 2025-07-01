package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class GameEffectResult {
    private final StringResult rawValue;

    public GameEffectResult(ConfigurationSection section, String key, String defaultEffectId) {
        this.rawValue = new StringResult(section, key, defaultEffectId);
    }

    public GameEffectResult(String key, String defaultEffectId) {
        this.rawValue = new StringResult(key, defaultEffectId);
    }

    public IGameEffect get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return null;
        return ChemistryManager.getInstance().getEffect(result);
    }
}
