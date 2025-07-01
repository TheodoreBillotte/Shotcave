package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class IntResult {
    private final StringResult rawValue;
    private int defaultValue = 0;

    public IntResult(ConfigurationSection section, String key, int defaultValue) {
        this.rawValue = new StringResult(section, key, Integer.toString(defaultValue));
        this.defaultValue = defaultValue;
    }

    public IntResult(String key, int defaultValue) {
        this.rawValue = new StringResult(key, Integer.toString(defaultValue));
        this.defaultValue = defaultValue;
    }

    public IntResult(int defaultValue) {
        this.rawValue = null;
        this.defaultValue = defaultValue;
    }

    public int get(VariablesPackage variablesPackage) {
        if (this.rawValue == null)
            return defaultValue;

        try {
            return Integer.parseInt(this.rawValue.get(variablesPackage));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

}
