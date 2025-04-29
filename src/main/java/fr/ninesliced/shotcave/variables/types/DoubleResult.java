package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariableParser;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class DoubleResult {
    private final StringResult rawValue;
    private final double defaultValue;

    public DoubleResult(ConfigurationSection section, String key, double defaultValue) {
        this.rawValue = new StringResult(section, key, String.valueOf(defaultValue));
        this.defaultValue = defaultValue;
    }

    public double get(VariablesPackage variablesPackage) {
        try {
            return Double.parseDouble(this.rawValue.get(variablesPackage));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

}
