package fr.theobosse.shotcave.variables.types;

import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.variables.VariablesPackage;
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
