package fr.bytebroth.shotcave.variables.types;

import fr.bytebroth.shotcave.api.chemistry.GameEffect;
import fr.bytebroth.shotcave.manager.ChemistryManager;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class GameEffectResult {
    private final StringResult rawValue;

    public GameEffectResult(ConfigurationSection section, String key, String defaultEffectId) {
        this.rawValue = new StringResult(section, key, defaultEffectId);
    }

    public GameEffectResult(String key, String defaultEffectId) {
        this.rawValue = new StringResult(key, defaultEffectId);
    }

    public GameEffect get(VariablesPackage variablesPackage) {
        String result = rawValue.get(variablesPackage);
        if (result == null)
            return null;
        return ChemistryManager.getEffectStatic(result);
    }
}
