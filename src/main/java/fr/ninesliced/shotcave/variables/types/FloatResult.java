package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class FloatResult {
    private final DoubleResult rawValue;

    public FloatResult(ConfigurationSection section, String key, float defaultValue) {
        this.rawValue = new DoubleResult(section, key, defaultValue);
    }

    public float get(VariablesPackage variablesPackage) {
        return (float) rawValue.get(variablesPackage);
    }
}
